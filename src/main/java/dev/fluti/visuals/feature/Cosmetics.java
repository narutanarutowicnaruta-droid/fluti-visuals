
package dev.fluti.visuals.feature;

import dev.fluti.visuals.config.ConfigManager;
import dev.fluti.visuals.config.FlutiConfig;
import dev.fluti.visuals.hud.Projector;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Client-only cosmetic overlay. Wings, halo and hat are drawn as projected 2D geometry,
 * not as vanilla particles. This keeps particle count at zero for these cosmetics.
 * The overlay is intentionally limited to third-person view and the local player.
 */
public final class Cosmetics {
    private static final int SEGMENTS = 28;

    private Cosmetics() {}

    public static void init() {
        // Rendering is attached to the HUD from HudManager.
    }

    public static void render(DrawContext ctx, float tickProgress) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;

        if (p == null || mc.world == null || mc.options.hudHidden
                || mc.options.getPerspective().isFirstPerson()) {
            return;
        }

        FlutiConfig c = ConfigManager.get();

        String ring = c.headRing;
        String wings = c.wings;

        if (c.god) {
            if ("OFF".equals(ring)) ring = "GOLD";
            if ("OFF".equals(wings)) wings = "WHITE";
        }

        if ("OFF".equals(ring) && "OFF".equals(wings)
                && !"CHINESE".equals(c.hat)) {
            return;
        }

        Projector pr = Projector.create(ctx, tickProgress);
        var pos = p.getLerpedPos(tickProgress);

        double yaw = Math.toRadians(p.getBodyYaw());

        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);

        double rx = -Math.cos(yaw);
        double rz = -Math.sin(yaw);

        // FIX: declare now before using it.
        long now = System.currentTimeMillis();

        double bob = Math.sin(now / 210.0) * 0.025;
        double top = pos.y + p.getEyeHeight(p.getPose()) + 0.22 + bob;

        if ("CHINESE".equals(c.hat)) {
            drawHat(
                    ctx, pr,
                    pos.x, top, pos.z,
                    c.hatScale,
                    color(c.hatColor),
                    now
            );
        }

        if (!"OFF".equals(ring)) {
            drawHalo(
                    ctx, pr,
                    pos.x,
                    top + 0.45 * c.ringScale,
                    pos.z,
                    0.50 * c.ringScale,
                    color(ring),
                    now
            );
        }

        if (!"OFF".equals(wings)) {
            drawWings(
                    ctx, pr,
                    pos.x,
                    pos.y + 1.30,
                    pos.z,
                    fx, fz, rx, rz,
                    color(wings),
                    now,
                    p.getVelocity().horizontalLengthSquared() > 0.002
            );
        }
    }

    private static int color(String name) {
        return switch (name) {
            case "STRAW", "GOLD" -> 0xFFFFD36A;
            case "BLUE" -> 0xFF55A7FF;
            case "CYAN" -> 0xFF43E8FF;
            case "RED" -> 0xFFFF596D;
            case "GREEN" -> 0xFF53E69A;
            case "PURPLE" -> 0xFFB47CFF;
            default -> 0xFFF4F1FF;
        };
    }

    private static double[] project(
            Projector pr,
            double x,
            double y,
            double z
    ) {
        return pr.project(x, y, z);
    }

    private static void line(
            DrawContext ctx,
            double[] a,
            double[] b,
            int argb,
            int width
    ) {
        if (a == null || b == null) return;

        int x0 = (int) a[0];
        int y0 = (int) a[1];
        int x1 = (int) b[0];
        int y1 = (int) b[1];

        int steps = Math.max(
                Math.abs(x1 - x0),
                Math.abs(y1 - y0)
        );

        if (steps > 700) return;

        if (steps == 0) {
            ctx.fill(x0, y0, x0 + width, y0 + width, argb);
            return;
        }

        for (int i = 0; i <= steps; i++) {
            int x = x0 + (x1 - x0) * i / steps;
            int y = y0 + (y1 - y0) * i / steps;

            ctx.fill(
                    x - width / 2,
                    y - width / 2,
                    x + (width + 1) / 2,
                    y + (width + 1) / 2,
                    argb
            );
        }
    }

    private static void drawHalo(
            DrawContext ctx,
            Projector pr,
            double x,
            double y,
            double z,
            double r,
            int color,
            long now
    ) {
        double spin = now / 1800.0;
        double[] prev = null;

        for (int i = 0; i <= SEGMENTS; i++) {
            double a = 2 * Math.PI * i / SEGMENTS + spin;

            double[] cur = project(
                    pr,
                    x + Math.cos(a) * r,
                    y,
                    z + Math.sin(a) * r
            );

            if (prev != null) {
                line(ctx, prev, cur,
                        (color & 0x00FFFFFF) | 0x66000000, 5);
                line(ctx, prev, cur, color, 2);
            }

            prev = cur;
        }

        double[] gem = project(
                pr,
                x + Math.cos(spin) * r,
                y,
                z + Math.sin(spin) * r
        );

        if (gem != null) {
            ctx.fill(
                    (int) gem[0] - 2,
                    (int) gem[1] - 2,
                    (int) gem[0] + 3,
                    (int) gem[1] + 3,
                    0xFFFFFFFF
            );
        }
    }

    private static void drawHat(
            DrawContext ctx,
            Projector pr,
            double x,
            double top,
            double z,
            double scale,
            int color,
            long now
    ) {
        double s = Math.max(0.55, Math.min(1.8, scale));
        double[] previous = null;

        for (int i = 0; i <= SEGMENTS; i++) {
            double a = 2 * Math.PI * i / SEGMENTS;

            double[] cur = project(
                    pr,
                    x + Math.cos(a) * 0.82 * s,
                    top,
                    z + Math.sin(a) * 0.82 * s
            );

            if (previous != null) {
                line(ctx, previous, cur,
                        (color & 0x00FFFFFF) | 0xAA000000, 4);
            }

            previous = cur;
        }

        for (int k = 0; k < 4; k++) {
            double r = 0.78 * s * (1 - k * 0.22);
            double yy = top + 0.06 * s + k * 0.095 * s;

            previous = null;

            for (int i = 0; i <= SEGMENTS; i++) {
                double a = 2 * Math.PI * i / SEGMENTS;

                double[] cur = project(
                        pr,
                        x + Math.cos(a) * r,
                        yy,
                        z + Math.sin(a) * r
                );

                if (previous != null) {
                    line(ctx, previous, cur, color, 2);
                }

                previous = cur;
            }
        }

        double[] tip = project(
                pr, x, top + 0.40 * s, z
        );

        double[] brim = project(
                pr, x, top, z
        );

        line(ctx, brim, tip, 0xFFFFF0C0, 2);
    }

    private static void drawWings(
            DrawContext ctx,
            Projector pr,
            double x,
            double y,
            double z,
            double fx,
            double fz,
            double rx,
            double rz,
            int color,
            long now,
            boolean moving
    ) {
        double flap = Math.sin(now / 230.0) * 0.10
                + (moving ? 0.10 : 0);

        for (int side = -1; side <= 1; side += 2) {
            double rootX = x - fx * 0.24 + rx * side * 0.16;
            double rootY = y;
            double rootZ = z - fz * 0.24 + rz * side * 0.16;

            double[] root = project(
                    pr, rootX, rootY, rootZ
            );

            for (int k = 0; k < 6; k++) {
                double len = 0.48 + k * 0.16;
                double angle = Math.toRadians(68 - k * 10) + flap;

                double lat = Math.cos(angle) * len;
                double up = Math.sin(angle) * len;

                double tx = rootX
                        + rx * side * (0.18 + lat)
                        - fx * (0.08 + k * 0.035);

                double tz = rootZ
                        + rz * side * (0.18 + lat)
                        - fz * (0.08 + k * 0.035);

                double ty = rootY + up;

                double[] tip = project(
                        pr, tx, ty, tz
                );

                int shade = (k % 2 == 0)
                        ? color
                        : blend(color, 0xFFFFFFFF, 0.35);

                line(
                        ctx, root, tip,
                        (shade & 0x00FFFFFF) | 0x55000000,
                        7
                );

                line(
                        ctx, root, tip,
                        (shade & 0x00FFFFFF) | 0xCC000000,
                        3
                );

                double mx = (rootX + tx) * 0.5;
                double my = (rootY + ty) * 0.5;
                double mz = (rootZ + tz) * 0.5;

                double[] mid = project(
                        pr,
                        mx + rx * side * 0.07,
                        my + 0.05,
                        mz + rz * side * 0.07
                );

                line(ctx, mid, tip, 0xBFFFFFFF, 1);
            }

            double[] outer = project(
                    pr,
                    rootX + rx * side * 1.25 - fx * 0.24,
                    rootY + 0.35 + flap,
                    rootZ + rz * side * 1.25 - fz * 0.24
            );

            line(ctx, root, outer, 0xAAFFFFFF, 2);
        }
    }

    private static int blend(int a, int b, double t) {
        int r = (int) (
                ((a >> 16) & 255) * (1 - t)
                        + ((b >> 16) & 255) * t
        );

        int g = (int) (
                ((a >> 8) & 255) * (1 - t)
                        + ((b >> 8) & 255) * t
        );

        int bl = (int) (
                (a & 255) * (1 - t)
                        + (b & 255) * t
        );

        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }
}
