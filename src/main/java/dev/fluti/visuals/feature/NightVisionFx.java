package dev.fluti.visuals.feature;

import dev.fluti.visuals.config.ConfigManager;
import net.minecraft.client.MinecraftClient;

/**
 * Клієнтське нічне бачення без зілля та без зміни світу/інших гравців.
 * Коректно зберігає й відновлює початкову яскравість (gamma).
 */
public final class NightVisionFx {
    private static Double savedGamma = null;
    private static boolean applied = false;

    private NightVisionFx() {}

    public static void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null) return;
        boolean want = ConfigManager.get().nightVision;
        var gammaOpt = mc.options.getGamma();
        if (want) {
            if (!applied) {
                savedGamma = gammaOpt.getValue();
                applied = true;
            }
            if (gammaOpt.getValue() < 4.0) {
                gammaOpt.setValue(4.0);
            }
        } else if (applied) {
            if (savedGamma != null) {
                gammaOpt.setValue(savedGamma);
            }
            savedGamma = null;
            applied = false;
        }
    }

    public static void restoreNow() {
        ConfigManager.get().nightVision = false;
        tick();
    }
}
