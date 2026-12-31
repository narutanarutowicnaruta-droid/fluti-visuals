package dev.fluti.visuals.feature;

/** Night vision is rendered by NightVisionMixin through Minecraft's lightmap pipeline. */
public final class NightVisionFx {
    private NightVisionFx() {}
    public static void tick() { /* The mixin reads the live config value each frame. */ }
    public static void restoreNow() { /* No player/world state is modified. */ }
}
