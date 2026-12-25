package dev.fluti.visuals.hud;

import dev.fluti.visuals.config.ConfigManager;
import dev.fluti.visuals.config.FlutiConfig;
import dev.fluti.visuals.feature.Opts;
import dev.fluti.visuals.feature.WaypointManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.Locale;

/** Легкі 2D-мітки: одна проєкція та кілька HUD-прямокутників на точку, без 3D-кілець і частинок. */
public final class WaypointRenderer {
    private static final int MAX_VISIBLE_MARKS = 64;
    private static final double MAX_DISTANCE = 100_000.0;

    private WaypointRenderer() {}

    public static void render(DrawContext ctx, float tickProgress) {
        FlutiConfig config = ConfigManager.get();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!config.showMarks || mc.player == null || mc.world == null || mc.options.hudHidden) return;
        if (config.waypoints == null || config.waypoints.isEmpty()) return;

        Projector projector = Projector.create(ctx, tickProgress);
        TextRenderer text = mc.textRenderer;
        int screenW = ctx.getScaledWindowWidth(), screenH = ctx.getScaledWindowHeight();
        String server = WaypointManager.server(mc);
        String dimension = WaypointManager.dim(mc);
        int rendered = 0, examined = 0;

        for (FlutiConfig.Waypoint mark : config.waypoints) {
            if (++examined > 256) break;
            if (mark == null || !server.equals(mark.server) || !dimension.equals(mark.dim)) continue;
            double dx = mark.x - projector.eye.x;
            double dy = mark.y - projector.eye.y;
            double dz = mark.z - projector.eye.z;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance > MAX_DISTANCE) continue;

            double[] point = projector.project(mark.x, mark.y + 1.0, mark.z);
            if (point == null) continue;
            int sx = (int) Math.round(point[0]);
            int sy = (int) Math.round(point[1]);
            if (sx < 8 || sx > screenW - 8 || sy < 8 || sy > screenH - 28) continue;

            int rgb = Opts.markRgb(config.markColor, mark.color) & 0xFFFFFF;
            int color = 0xFF000000 | rgb;
            // Мінімалістичний 2D-маркер: контур і центральна точка. Без циклів малювання 3D-геометрії.
            ctx.fill(sx - 5, sy - 5, sx + 5, sy + 5, 0xA0000000 | rgb);
            ctx.fill(sx - 3, sy - 3, sx + 3, sy + 3, color);
            ctx.fill(sx - 1, sy - 1, sx + 1, sy + 1, 0xFFFFFFFF);

            String name = mark.name == null || mark.name.isBlank() ? "Waypoint" : mark.name;
            String details = config.markDist ? fmt(distance) :
                    ((int) Math.floor(mark.x) + " " + (int) Math.floor(mark.y) + " " + (int) Math.floor(mark.z));
            ctx.drawCenteredTextWithShadow(text, name, sx, sy - 18, color);
            ctx.drawCenteredTextWithShadow(text, details, sx, sy + 8, 0xFFFFFFFF);
            if (++rendered >= MAX_VISIBLE_MARKS) break;
        }
    }

    private static String fmt(double distance) {
        return distance < 1000.0 ? String.format(Locale.ROOT, "%.0f m", distance)
                : String.format(Locale.ROOT, "%.1f km", distance / 1000.0);
    }
}
