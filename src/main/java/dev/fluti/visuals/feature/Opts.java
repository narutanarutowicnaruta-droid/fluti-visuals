package dev.fluti.visuals.feature;

import java.util.List;

/** Списки варіантів для меню. */
public final class Opts {
    public static final List<String> PARTICLES = List.of("OFF", "SPARKS", "HEARTS", "STARS", "SMOKE", "FLAMES", "SNOW", "NOTES", "MAGIC", "SOUL", "CRIT");
    public static final List<String> KILL_BEAM = List.of("OFF", "LIGHTNING", "BLUE", "CYAN", "GOLD", "RED", "GREEN", "PURPLE", "WHITE");
    public static final List<String> KILL_BURST = List.of("OFF", "TOTEM", "FIREWORK", "HEARTS", "SOUL", "EXPLOSION", "SMOKE", "STARS");
    public static final List<String> HM_COLOR = List.of("WHITE", "RED", "CYAN", "GREEN", "GOLD", "PURPLE");
    public static final List<String> HM_STYLE = List.of("X", "PLUS", "DOT");

    public static final List<String> THEMES = List.of("PURPLE", "BLUE", "GREEN", "RED", "PINK", "GOLD");

    public static final List<String> MARK_COLORS = List.of("BLUE", "CYAN", "PURPLE", "PINK", "GOLD", "GREEN", "RED", "WHITE", "AUTO");
    public static final List<String> MARK_FX = List.of("OFF", "GLOW", "PULSE", "ORBIT", "ALL");

    public static final List<String> TRAIL = List.of("OFF", "WHITE", "BLUE", "CYAN", "GOLD", "RED", "GREEN", "PURPLE");
    public static final List<String> STEP = List.of("OFF", "SPARKS", "SNOW", "SMOKE", "FLAMES", "MAGIC");
    public static final List<String> TOTEM = List.of("OFF", "CONFETTI", "BURST");
    public static final List<String> VIGNETTE = List.of("OFF", "HEALTH", "DARK", "BLUE", "GOLD");
    public static final List<String> TINT = List.of("OFF", "RED", "WARM", "COLD", "PINK", "GREEN", "DARK");
    public static final List<String> WEATHER = List.of("OFF", "SNOW", "RAIN", "ASH", "PETALS");
    public static final List<String> SKY = List.of("OFF", "RED", "SUNSET", "AURORA", "NEON", "VOID", "SPACE", "PURPLE", "PINK");

    private static int lerpRgb(int a, int b, double t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (g << 8) | bl;
    }

    /** Колір неба за режимом; AURORA і NEON плавно переливаються. -1 = не міняти. */
    public static int skyRgb(String n) {
        double s = 0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 3500.0);
        return switch (n) {
            case "RED" -> 0xB82028;
            case "SUNSET" -> 0xFF7A3C;
            case "AURORA" -> lerpRgb(0x2BD9A0, 0x8B5CF6, s);
            case "NEON" -> lerpRgb(0x1B3BFF, 0xFF2BD6, s);
            case "VOID" -> 0x050510;
            case "SPACE" -> 0x0B0B2A;
            case "PURPLE" -> 0x6A3FA0;
            case "PINK" -> 0xFF77C8;
            default -> -1;
        };
    }

    public static final List<String> HAT_COLORS = List.of("STRAW", "WHITE", "BLUE", "CYAN", "GOLD", "RED", "GREEN", "PURPLE");

    private Opts() {}

    public static int markRgb(String n, int auto) {
        return switch (n) {
            case "BLUE" -> 0x4D9FFF;
            case "CYAN" -> 0x30E6FF;
            case "PURPLE" -> 0xB450FF;
            case "PINK" -> 0xFF7CD0;
            case "GOLD" -> 0xFFC940;
            case "GREEN" -> 0x3DDC84;
            case "RED" -> 0xFF5C6C;
            case "WHITE" -> 0xFFFFFF;
            default -> auto & 0xFFFFFF;
        };
    }

    public static int accent(String t) {
        return switch (t) {
            case "BLUE" -> 0xFF4D9FFF;
            case "GREEN" -> 0xFF3DDC84;
            case "RED" -> 0xFFFF5C6C;
            case "PINK" -> 0xFFFF7CD0;
            case "GOLD" -> 0xFFFFC940;
            default -> 0xFF9B7CFF;
        };
    }

    public static int dim(int argb, float f) {
        int r = (int) (((argb >> 16) & 255) * f), g = (int) (((argb >> 8) & 255) * f), b = (int) ((argb & 255) * f);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static int color(String n) {
        return switch (n) {
            case "RED" -> 0xFF3030;
            case "CYAN" -> 0x30E6FF;
            case "GREEN" -> 0x30FF70;
            case "GOLD" -> 0xFFC828;
            case "PURPLE" -> 0xB450FF;
            default -> 0xFFFFFF;
        };
    }
}
