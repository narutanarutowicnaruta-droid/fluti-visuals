package dev.fluti.visuals.hud;

import dev.fluti.visuals.config.ConfigManager;
import dev.fluti.visuals.feature.LyricsPlayer;
import dev.fluti.visuals.feature.Opts;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Плашка «зараз грає» зверху по центру, як у Spotify: іконка, назва, час і смужка прогресу. */
public final class NowPlaying {
    private NowPlaying() {}

    private static String t(long ms) {
        long s = Math.max(0, ms / 1000);
        return (s / 60) + ":" + String.format("%02d", s % 60);
    }

    public static void render(DrawContext ctx) {
        var c = ConfigManager.get();
        if (!c.nowPlaying || !LyricsPlayer.playing() || LyricsPlayer.current().isEmpty()) return;
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        int acc = Opts.accent(c.theme);
        int w = 168, h = 26, x = (ctx.getScaledWindowWidth() - w) / 2, y = 24;
        ctx.fill(x + 1, y, x + w - 1, y + h, 0xC0120A22);
        ctx.fill(x, y + 1, x + w, y + h - 1, 0xC0120A22);
        // іконка: акцентний круг-квадрат з трикутником «грає»
        ctx.fill(x + 5, y + 5, x + 21, y + 21, acc);
        for (int i = 0; i < 5; i++) ctx.fill(x + 11 + i, y + 8 + i, x + 12 + i, y + 18 - i, 0xFFFFFFFF);
        ctx.drawText(tr, tr.trimToWidth(LyricsPlayer.current(), w - 34), x + 26, y + 4, 0xFFFFFFFF, true);
        long pos = LyricsPlayer.positionMs(), dur = LyricsPlayer.durationMs();
        ctx.drawText(tr, t(pos) + " / " + t(dur), x + 26, y + 14, 0xFFAAAAAA, false);
        int bx = x + 26, bw = w - 32;
        ctx.fill(bx, y + h - 4, bx + bw, y + h - 2, 0xFF3A3A4A);
        if (dur > 0) ctx.fill(bx, y + h - 4, bx + (int) (bw * Math.min(1.0, (double) pos / dur)), y + h - 2, acc);
    }
}
