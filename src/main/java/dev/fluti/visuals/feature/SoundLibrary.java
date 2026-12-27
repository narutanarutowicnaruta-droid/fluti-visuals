package dev.fluti.visuals.feature;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Stream;

/** Пресети ванільних звуків + твої .ogg з .minecraft/config/fluti/sounds/ (з'являються в списку автоматично). */
public final class SoundLibrary {
    public static final LinkedHashMap<String, String> PRESETS = new LinkedHashMap<>();

    static {
        p("BELL", "block.bell.use");
        p("CLICK", "ui.button.click");
        p("PLING", "block.note_block.pling");
        p("CHIME", "block.amethyst_block.chime");
        p("HARP", "block.note_block.harp");
        p("BASS", "block.note_block.bass");
        p("SNARE", "block.note_block.snare");
        p("HAT", "block.note_block.hat");
        p("XYLOPHONE", "block.note_block.xylophone");
        p("BIT", "block.note_block.bit");
        p("COWBELL", "block.note_block.cow_bell");
        p("FLUTE", "block.note_block.flute");
        p("GUITAR", "block.note_block.guitar");
        p("ORB", "entity.experience_orb.pickup");
        p("LEVELUP", "entity.player.levelup");
        p("ARROW_HIT", "entity.arrow.hit_player");
        p("ANVIL", "block.anvil.land");
        p("GLASS", "block.glass.break");
        p("TOTEM", "item.totem.use");
        p("THUNDER", "entity.lightning_bolt.thunder");
        p("BEACON", "block.beacon.activate");
        p("BEACON_POWER", "block.beacon.power_select");
        p("TRIDENT", "item.trident.thunder");
        p("CRIT", "entity.player.attack.crit");
        p("SWEEP", "entity.player.attack.sweep");
        p("STRONG", "entity.player.attack.strong");
        p("SHIELD_BREAK", "item.shield.break");
        p("ENDER_DEATH", "entity.ender_eye.death");

        // Human-like pain / groan presets for hit sounds.
        // These use Minecraft's built-in voice samples, so no external audio files are required.
        p("HUMAN_GROAN", "entity.player.hurt");
        p("DEEP_GROAN", "entity.player.hurt");
        p("DROWN_GROAN", "entity.player.hurt_drown");
        p("FREEZE_GROAN", "entity.player.hurt_freeze");
        p("FIRE_GROAN", "entity.player.hurt_on_fire");
        p("ZOMBIE_GROAN", "entity.zombie.hurt");
        p("HUSK_GROAN", "entity.husk.hurt");
        p("PIGLIN_GROAN", "entity.piglin.hurt");
        p("ENDERMAN_GROAN", "entity.enderman.hurt");
        p("WARDEN_GROAN", "entity.warden.hurt");

        // Impact / combat presets.
        p("STONE_HIT", "block.stone.hit");
        p("DEEPSLATE_HIT", "block.deepslate.hit");
        p("HEAVY_ANVIL", "block.anvil.land");
        p("HEAVY_PUNCH", "entity.player.attack.knockback");
        p("CRITICAL_HIT", "entity.player.attack.crit");
        p("SWORD_SWING", "entity.player.attack.sweep");
        p("SHIELD_IMPACT", "item.shield.block");
        p("METAL_CLANG", "block.anvil.hit");
        p("GLASS_IMPACT", "block.glass.hit");
        p("AMETHYST_IMPACT", "block.amethyst_block.hit");
        p("ELECTRIC", "entity.lightning_bolt.impact");
        p("ENDER_IMPACT", "entity.enderman.teleport");
        p("TOTEM_POP", "item.totem.use");
        p("FIRE_IMPACT", "item.firecharge.use");
        p("EXPLOSION", "entity.generic.explode");
    }

    private SoundLibrary() {}

    private static void p(String key, String id) { PRESETS.put(key, id); }

    public static Path dir() { return FabricLoader.getInstance().getConfigDir().resolve("fluti/sounds"); }

    public static List<String> files() {
        List<String> out = new ArrayList<>();
        try (Stream<Path> s = Files.list(dir())) {
            s.map(f -> f.getFileName().toString()).filter(n -> n.toLowerCase().endsWith(".ogg")).sorted().forEach(out::add);
        } catch (Exception ignored) { }
        return out;
    }

    public static List<String> options() {
        List<String> out = new ArrayList<>();
        out.add("OFF");
        out.addAll(PRESETS.keySet());
        for (String f : files()) out.add("FILE:" + f);
        return out;
    }

    public static void play(String choice, float vol, float pitch, String fallbackFile) {
        play(choice, vol, pitch, fallbackFile, 0f);
    }

    /** maxSec більше 0: довгий звук автоматично обрізається до цієї кількості секунд. */
    public static void play(String choice, float vol, float pitch, String fallbackFile, float maxSec) {
        if (choice == null || choice.equals("OFF") || choice.equals("CUSTOM")) return;
        float v = Math.max(0f, Math.min(1f, vol));
        if (choice.startsWith("FILE:")) {
            int src = OggPlayer.start(dir().resolve(choice.substring(5)), v, pitch, maxSec, true);
            if (src < 0) {
                var mc = MinecraftClient.getInstance();
                if (mc.player != null) mc.player.sendMessage(Text.literal("Sound: " + OggPlayer.lastError), true);
            }
            return;
        }
        String id = PRESETS.get(choice);
        if (id != null) ui(id, pitch, v);
    }

    public static void tick() { OggPlayer.tick(); }

    public static void ui(String id, float pitch, float vol) {
        MinecraftClient.getInstance().getSoundManager()
                .play(PositionedSoundInstance.master(SoundEvent.of(Identifier.ofVanilla(id)), pitch, vol));
    }
}
