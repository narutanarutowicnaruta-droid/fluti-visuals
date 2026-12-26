
package dev.fluti.visuals.feature;

import dev.fluti.visuals.config.ConfigManager;
import dev.fluti.visuals.config.FlutiConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fluti Visuals 0.7.0 Sound FX Manager.
 * Supports custom OGG sounds and cooldown protection.
 */
public final class SoundFxManager {

    public enum EventKind {
        HIT,
        HURT_GROAN,
        CRIT,
        KILL,
        BEAM_SHOT,
        BEAM_HIT
    }

    private static final Map<EventKind, Long> LAST_PLAYED =
            new ConcurrentHashMap<>();

    private SoundFxManager() {}

    public static Path customSoundsDir() {
        return FabricLoader.getInstance()
                .getConfigDir()
                .resolve("fluti/sounds");
    }

    public static boolean play(EventKind kind) {
        FlutiConfig cfg = ConfigManager.get();

        if (!isEnabled(cfg, kind)) {
            return false;
        }

        long now = System.currentTimeMillis();
        long prev = LAST_PLAYED.getOrDefault(kind, 0L);

        if (now - prev < Math.max(0L, cfg.soundCooldownMs)) {
            return false;
        }

        LAST_PLAYED.put(kind, now);

        Path customOgg = customSoundsDir()
                .resolve(kind.name().toLowerCase() + ".ogg");

        if (Files.isRegularFile(customOgg)) {
            OggPlayer.start(
                    customOgg,
                    cfg.soundVolume,
                    1.0f,
                    0.8f,
                    true
            );
            return true;
        }

        Identifier id = switch (kind) {
            case HIT -> Identifier.of("fluti", "fx_hit");
            case HURT_GROAN -> Identifier.of("fluti", "fx_hurt_groan");
            case CRIT -> Identifier.of("fluti", "fx_crit");
            case KILL -> Identifier.of("fluti", "fx_kill");
            case BEAM_SHOT -> Identifier.of("fluti", "fx_beam_shot");
            case BEAM_HIT -> Identifier.of("fluti", "fx_beam_hit");
        };

        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc != null && mc.getSoundManager() != null) {
            mc.getSoundManager().play(
                    PositionedSoundInstance.master(
                            SoundEvent.of(id),
                            1.0f,
                            cfg.soundVolume
                    )
            );

            return true;
        }

        return false;
    }

    private static boolean isEnabled(
            FlutiConfig cfg,
            EventKind kind
    ) {
        return switch (kind) {
            case HIT -> cfg.soundHitEnabled;
            case HURT_GROAN -> cfg.soundHurtEnabled;
            case CRIT -> cfg.soundCritEnabled;
            case KILL -> cfg.soundKillEnabled;
            case BEAM_SHOT -> cfg.soundBeamEnabled;
            case BEAM_HIT -> cfg.soundBeamHitEnabled;
        };
    }
}
