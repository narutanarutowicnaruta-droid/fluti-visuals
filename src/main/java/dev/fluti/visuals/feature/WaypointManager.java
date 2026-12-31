package dev.fluti.visuals.feature;

import dev.fluti.visuals.config.ConfigManager;
import dev.fluti.visuals.config.FlutiConfig;
import dev.fluti.visuals.config.Lang;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Waypoints are stored separately for each server and dimension. */
public final class WaypointManager {
    private static final int[] PALETTE = {0xFF5C6C, 0x3DDC84, 0x4D9FFF, 0xFFC940, 0xB450FF, 0x30E6FF, 0xFF7CD0};
    private WaypointManager() {}

    public static String server(MinecraftClient mc) {
        var e = mc.getCurrentServerEntry();
        return e == null ? "local" : e.address;
    }
    public static String dim(MinecraftClient mc) {
        return mc.world == null ? "" : mc.world.getRegistryKey().getValue().toString();
    }
    public static List<FlutiConfig.Waypoint> here() {
        MinecraftClient mc = MinecraftClient.getInstance();
        List<FlutiConfig.Waypoint> out = new ArrayList<>();
        if (mc.world == null) return out;
        String s = server(mc), d = dim(mc);
        for (FlutiConfig.Waypoint w : ConfigManager.get().waypoints)
            if (s.equals(w.server) && d.equals(w.dim)) out.add(w);
        return out;
    }
    public static void add(String name) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        FlutiConfig cfg = ConfigManager.get();
        FlutiConfig.Waypoint w = new FlutiConfig.Waypoint();
        w.type = "TRAP".equalsIgnoreCase(cfg.activeWaypointType) ? "TRAP" : "NORMAL";
        w.name = (name == null || name.isBlank()) ? Lang.get("mark.default") + " " + (here().size() + 1) : name.trim();
        w.x = mc.player.getX(); w.y = mc.player.getY(); w.z = mc.player.getZ();
        w.server = server(mc); w.dim = dim(mc);
        int paletteColor = PALETTE[here().size() % PALETTE.length];
        w.color = "TRAP".equals(w.type) ? Opts.markRgb(cfg.trapColorMode, cfg.trapColor) : Opts.markRgb(cfg.markColor, paletteColor);
        cfg.waypoints.add(w);
        ConfigManager.save();
        mc.player.sendMessage(Text.literal(("TRAP".equals(w.type) ? "Trap marker added: " : "Marker added: ") + w.name), true);
        SoundLibrary.ui("block.amethyst_block.chime", 1.5f, 0.5f);
    }
    /** B places the currently selected marker type. Deletion is deliberately handled by the GUI X button. */
    public static void toggleHere(MinecraftClient mc) { add(null); }
}
