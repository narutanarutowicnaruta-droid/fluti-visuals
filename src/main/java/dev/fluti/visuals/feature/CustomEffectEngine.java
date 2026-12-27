package dev.fluti.visuals.feature;

import dev.fluti.visuals.config.ConfigManager;
import dev.fluti.visuals.config.FlutiConfig;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/**
 * Власна система візуальних ефектів 0.7.0 (не залежить від ванільних частинок).
 * Має жорсткий ліміт кількості об'єктів і очищення для слабких ПК.
 */
public final class CustomEffectEngine {
    public enum EffectType {
        HIT, CRIT, SPARK, SHARD, RING, DAMAGE, KILL, BEAM, TRAIL
    }

    public static final class FxInstance {
        public final EffectType type;
        public final double x, y, z;
        public final double vx, vy, vz;
        public final int color;
        public final float size;
        public final float alpha;
        public final boolean glow;
        public final float maxAge;
        public float age;

        public FxInstance(EffectType type, double x, double y, double z,
                          double vx, double vy, double vz,
                          int color, float size, float alpha, boolean glow, float maxAge) {
            this.type = type;
            this.x = x; this.y = y; this.z = z;
            this.vx = vx; this.vy = vy; this.vz = vz;
            this.color = color;
            this.size = size;
            this.alpha = alpha;
            this.glow = glow;
            this.maxAge = Math.max(0.05f, maxAge);
        }

        public boolean expired() { return age >= maxAge; }
    }

    private static final Deque<FxInstance> ACTIVE = new ArrayDeque<>();
    private static final Random RNG = new Random();

    private CustomEffectEngine() {}

    public static void spawnBurst(EffectType type, double x, double y, double z, int countOverride) {
        FlutiConfig cfg = ConfigManager.get();
        int maxTotal = Math.max(64, Math.min(2000, cfg.fxMaxTotal));
        int count = countOverride > 0 ? countOverride : Math.max(1, Math.min(64, cfg.fxCount));
        double speed = Math.max(0.05, cfg.fxSpeed);

        for (int i = 0; i < count; i++) {
            while (ACTIVE.size() >= maxTotal) {
                ACTIVE.pollFirst();
            }
            double angle = RNG.nextDouble() * Math.PI * 2.0;
            double spd = (0.35 + RNG.nextDouble() * 0.85) * speed * 0.12;
            double vx = Math.cos(angle) * spd;
            double vy = (0.2 + RNG.nextDouble() * 0.7) * speed * 0.12;
            double vz = Math.sin(angle) * spd;
            ACTIVE.addLast(new FxInstance(
                    type, x, y, z, vx, vy, vz,
                    cfg.fxColor, cfg.fxSize, cfg.fxAlpha, cfg.fxGlow, cfg.fxLifetime
            ));
        }
    }

    public static void tick(float dtSeconds) {
        var it = ACTIVE.iterator();
        while (it.hasNext()) {
            FxInstance fx = it.next();
            fx.age += dtSeconds;
            if (fx.expired()) {
                it.remove();
            }
        }
    }

    public static void clear() { ACTIVE.clear(); }
    public static Deque<FxInstance> active() { return ACTIVE; }
}
