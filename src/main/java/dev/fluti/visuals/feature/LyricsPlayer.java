package dev.fluti.visuals.feature;

import dev.fluti.visuals.FlutiClient;
import dev.fluti.visuals.config.ConfigManager;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import javax.sound.sampled.Clip;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Пісня: config/fluti/songs/назва.ogg (+ назва.lrc). Субтитри синхронізуються з позицією відтворення. */
public final class LyricsPlayer {
    private record Line(long ms, String text) {}

    private static final Pattern TS = Pattern.compile("\\[(\\d+):(\\d+(?:\\.\\d+)?)\\]");
    private static List<Line> lines = List.of();
    private static Clip clip;
    private static volatile boolean loading;
    private static int token;
    private static String current = "";
    private static boolean wasPlaying;
    private static long startedNs;

    private LyricsPlayer() {}

    public static Path dir() { return FabricLoader.getInstance().getConfigDir().resolve("fluti/songs"); }

    public static List<String> songs() {
        List<String> out = new ArrayList<>();
        try (Stream<Path> s = Files.list(dir())) {
            s.map(f -> f.getFileName().toString()).filter(n -> n.toLowerCase().endsWith(".ogg"))
                    .map(n -> n.substring(0, n.length() - 4)).sorted().forEach(out::add);
        } catch (Exception ignored) { }
        return out;
    }

    public static boolean playing() { return loading || (clip != null && clip.isRunning()); }

    public static void toggle(String name) { if (playing()) stop(); else start(name); }

    public static void start(String name) {
        stop();
        if (name == null || name.isBlank()) { AudioPlayer.report("no song selected"); return; }
        Path f = dir().resolve(name + ".ogg");
        if (!Files.isRegularFile(f)) { AudioPlayer.report("song file not found: " + name + ".ogg"); return; }
        final int my = ++token;
        current = name;
        loading = true;
        MinecraftClient mc = MinecraftClient.getInstance();
        CompletableFuture.supplyAsync(() -> AudioPlayer.load(f)).thenAccept(pcm -> mc.execute(() -> {
            if (my != token) return;                           // поки вантажилось, натиснули стоп
            loading = false;
            if (pcm == null) return;
            lines = loadLines(name);
            clip = AudioPlayer.playPcm(pcm, ConfigManager.get().songVolume, 1f, 0f);
            wasPlaying = clip != null;
            startedNs = System.nanoTime();
        }));
    }

    public static void stop() {
        token++;
        wasPlaying = false;
        loading = false;
        AudioPlayer.stop(clip);
        clip = null;
        lines = List.of();
    }

    public static String current() { return current; }
    public static long positionMs() { return clip == null ? 0 : clip.getMicrosecondPosition() / 1000L; }
    public static long durationMs() { return clip == null ? 0 : clip.getMicrosecondLength() / 1000L; }

    /** Наступна (dir=1) або попередня (dir=-1) пісня з бібліотеки. */
    public static void next(int dir) {
        List<String> s = songs();
        if (s.isEmpty()) return;
        var c = ConfigManager.get();
        int i = s.indexOf(current.isEmpty() ? c.song : current);
        i = ((i < 0 ? 0 : i) + dir + s.size()) % s.size();
        c.song = s.get(i);
        start(c.song);
    }

    /** Щотіку: коли пісня дограла сама, вмикає наступну (якщо ввімкнено автовідтворення). */
    public static void tick() {
        if (wasPlaying && !loading && System.nanoTime() - startedNs > 1_500_000_000L && (clip == null || !clip.isRunning())) {
            wasPlaying = false;
            if (ConfigManager.get().musicAuto) next(1);
        }
    }

    private static List<Line> loadLines(String name) {
        Path lrc = dir().resolve(name + ".lrc");
        if (Files.isRegularFile(lrc)) return parse(lrc);
        for (String ext : new String[]{".srt", ".vtt"}) {
            Path f = dir().resolve(name + ext);
            if (Files.isRegularFile(f)) return parseSubs(f);
        }
        return List.of();
    }

    private static final Pattern SUBT = Pattern.compile("(?:(\\d+):)?(\\d{1,2}):(\\d{2})[.,](\\d{1,3})\\s*-->");

    /** Субтитри .srt/.vtt (наприклад, збережені з відео, на яке ти маєш право). */
    private static List<Line> parseSubs(Path f) {
        List<Line> out = new ArrayList<>();
        try {
            List<String> all = Files.readAllLines(f);
            for (int i = 0; i < all.size(); i++) {
                Matcher m = SUBT.matcher(all.get(i));
                if (!m.find()) continue;
                long h = m.group(1) == null ? 0 : Long.parseLong(m.group(1));
                long ms = ((h * 60 + Long.parseLong(m.group(2))) * 60 + Long.parseLong(m.group(3))) * 1000
                        + Long.parseLong((m.group(4) + "00").substring(0, 3));
                StringBuilder sb = new StringBuilder();
                for (int j = i + 1; j < all.size() && !all.get(j).isBlank(); j++)
                    sb.append(all.get(j).replaceAll("<[^>]*>", "").trim()).append(' ');
                String text = sb.toString().trim();
                if (!text.isEmpty()) out.add(new Line(ms, text));
            }
            out.sort(Comparator.comparingLong(Line::ms));
        } catch (Exception e) { FlutiClient.LOG.warn("Bad subtitles {}", f, e); }
        return out;
    }

    private static List<Line> parse(Path lrc) {
        List<Line> out = new ArrayList<>();
        if (!Files.isRegularFile(lrc)) return out;
        try {
            for (String raw : Files.readAllLines(lrc)) {
                Matcher m = TS.matcher(raw);
                List<Long> ts = new ArrayList<>();
                int end = 0;
                while (m.find()) {
                    ts.add((long) ((Integer.parseInt(m.group(1)) * 60 + Double.parseDouble(m.group(2))) * 1000));
                    end = m.end();
                }
                if (ts.isEmpty()) continue;
                String text = raw.substring(end).trim();
                for (long t : ts) out.add(new Line(t, text));
            }
            out.sort(Comparator.comparingLong(Line::ms));
        } catch (Exception e) { FlutiClient.LOG.warn("Bad lrc {}", lrc, e); }
        return out;
    }

    /** Великі субтитри по центру (розмір у меню). */
    public static void render(DrawContext ctx, float tp) {
        var c = ConfigManager.get();
        if (!c.lyricsOn || clip == null || !clip.isRunning() || lines.isEmpty()) return;
        long el = clip.getMicrosecondPosition() / 1000L + (long) c.lyricsOffset;
        int idx = -1;
        for (int i = 0; i < lines.size(); i++) { if (lines.get(i).ms() <= el) idx = i; else break; }
        if (idx < 0) return;
        String cur = lines.get(idx).text();
        if (cur.isBlank()) return;
        if (c.lyricsMode.equals("WORLD")) {            // слова висять у світі навколо тебе (як World Lyrics)
            long start = lines.get(idx).ms();
            long next = idx + 1 < lines.size() ? lines.get(idx + 1).ms() : start + 4000;
            dev.fluti.visuals.hud.WorldLyrics.draw(ctx, tp, cur, el - start, next - start, idx);
            return;
        }
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        float s = Math.max(1f, c.lyricsScale);
        int cx = ctx.getScaledWindowWidth() / 2;
        int y = ctx.getScaledWindowHeight() - (int) c.lyricsY - (int) (10 * s);
        int bw = (int) (tr.getWidth(cur) * s) + 16;
        ctx.fill(cx - bw / 2, y - 4, cx + bw / 2, y + (int) (9 * s) + 4, 0x90000000);
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.translate((float) cx, (float) y);
        m.scale(s, s);
        ctx.drawCenteredTextWithShadow(tr, cur, 0, 0, 0xFF000000 | c.lyricsColor);
        m.popMatrix();
        if (idx + 1 < lines.size() && !lines.get(idx + 1).text().isBlank())
            ctx.drawCenteredTextWithShadow(tr, lines.get(idx + 1).text(), cx, y + (int) (9 * s) + 8, 0xFF9999AA);
    }
}
