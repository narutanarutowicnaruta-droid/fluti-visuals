package dev.fluti.visuals.feature;

import dev.fluti.visuals.config.ConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.World;

/** Колір неба й туману (лише в Overworld): Green Screen або вибраний режим. Повертає -1, якщо нічого міняти. */
public final class SkyFx {
    private SkyFx() {}

    public static int rgb() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.world.getRegistryKey() != World.OVERWORLD) return -1;
        if (GreenScreen.on()) return GreenScreen.COLOR;
        return Opts.skyRgb(ConfigManager.get().sky);
    }
}
