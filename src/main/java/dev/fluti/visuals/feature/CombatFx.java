package dev.fluti.visuals.feature;

import dev.fluti.visuals.config.ConfigManager;
import dev.fluti.visuals.config.FlutiConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import dev.fluti.visuals.hud.Projector;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.util.ActionResult;

/**
 * Хітмаркер, частинки, звуки, промінь вбивства, статистика. Тільки клієнтська візуалізація.
 * Влучання підтверджується ТІЛЬКИ коли ціль справді отримала шкоду (hurtTime виріс): блок, невразливість,
 * промах по «привиду» більше не дають хітмаркера й звуку.
 */
public final class CombatFx {
    private static int hitTicks, killTicks, trackTicks, comboTicks, combo, kills;
    private static LivingEntity tracked;
    private static LivingEntity pendTarget;
    private static int pendTicks, pendHurt;
    private static float pendHealth;
    private static final List<HitVisual> HIT_VISUALS = new ArrayList<>();
    private static final class HitVisual { final LivingEntity entity; final float damage; final boolean crit; int age; HitVisual(LivingEntity e,float d,boolean c){entity=e;damage=d;crit=c;} }
    private static boolean pendCrit;
    private static final boolean[] ARMOR_WARNED = new boolean[4];

    private CombatFx() {}

    public static LivingEntity target() { return tracked; }
    public static int combo() { return combo; }
    public static int kills() { return kills; }

    public static void init() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity target) onAttack(player, target);
            return ActionResult.PASS;     // нічого не скасовуємо і не змінюємо
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> tick());
    }

    private static void onAttack(PlayerEntity p, LivingEntity target) {
        tracked = target; trackTicks = 80;
        pendTarget = target; pendTicks = 8; pendHurt = target.hurtTime; pendHealth = target.getHealth();
        pendCrit = p.fallDistance > 0 && !p.isOnGround() && !p.isClimbing() && !p.isTouchingWater()
                && !p.hasStatusEffect(StatusEffects.BLINDNESS) && !p.hasVehicle()
                && p.getAttackCooldownProgress(0.5f) > 0.9f;
    }

    private static void confirmHit(LivingEntity t, boolean crit) {
        FlutiConfig c = ConfigManager.get();
        hitTicks = 10;
        combo++; comboTicks = 60;
        SoundLibrary.play(c.hitSound, c.soundVolume, c.hitPitch, "hit.ogg", c.hitMaxSec);
        float damage = Math.max(0.0f, pendHealth - t.getHealth());
        HIT_VISUALS.add(new HitVisual(t, damage, crit));
        while (HIT_VISUALS.size() > 12) HIT_VISUALS.remove(0);
    }

    private static void tick() {
        if (hitTicks > 0) hitTicks--;
        for (Iterator<HitVisual> it = HIT_VISUALS.iterator(); it.hasNext();) { HitVisual v = it.next(); if (++v.age > 18 || v.entity.isRemoved()) it.remove(); }
        if (killTicks > 0) killTicks--;
        if (comboTicks > 0 && --comboTicks == 0) combo = 0;
        SoundLibrary.tick();
        KillFx.tick();
        armorCheck();

        if (tracked != null) {                                      // 1) вбивство (має пріоритет над звичайним влучанням)
            if (tracked.isDead()) {
                FlutiConfig c = ConfigManager.get();
                kills++;
                killTicks = 14; hitTicks = 0;
                SoundLibrary.play(c.killSound, c.soundVolume, c.killPitch, "kill.ogg", c.killMaxSec);
                KillFx.trigger(tracked.getX(), tracked.getY(), tracked.getZ(), c);
                if (pendTarget == tracked) pendTarget = null;
                tracked = null;
            } else if (--trackTicks <= 0) tracked = null;
        }
        if (pendTarget != null) {                                   // 2) підтвердження шкоди
            if (pendTarget.hurtTime > pendHurt) { confirmHit(pendTarget, pendCrit); pendTarget = null; }
            else if (--pendTicks <= 0) pendTarget = null;
        }
    }

    private static void armorCheck() {
        var p = MinecraftClient.getInstance().player;
        if (p == null) return;
        FlutiConfig c = ConfigManager.get();
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) {
            var s = p.getEquippedStack(slots[i]);
            if (s.isEmpty() || s.getMaxDamage() <= 0) { ARMOR_WARNED[i] = false; continue; }
            int pct = (s.getMaxDamage() - s.getDamage()) * 100 / s.getMaxDamage();
            if (pct <= 15) {
                if (!ARMOR_WARNED[i]) { ARMOR_WARNED[i] = true; SoundLibrary.play(c.armorWarn, c.soundVolume, 1f, "hit.ogg"); }
            } else if (pct > 25) ARMOR_WARNED[i] = false;
        }
    }

    /** Хітмаркер малюється 1px-квадратами: без шейдерів/пайплайнів, тож сумісно з Sodium/Iris. */
    public static void renderHitmarker(DrawContext ctx) {
        FlutiConfig c = ConfigManager.get();
        if (!c.hitmarkers || (hitTicks <= 0 && killTicks <= 0)) return;
        boolean kill = killTicks > 0;
        int alpha = (int) (255 * Math.min(1f, kill ? killTicks / 14f : hitTicks / 10f));
        int rgb = kill ? 0xFF3030 : Opts.color(c.hitmarkerColor);
        int col = (alpha << 24) | rgb;
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
        switch (c.hitmarkerStyle) {
            case "PLUS" -> {
                for (int i = 3; i <= 8; i++) {
                    ctx.fill(cx + i, cy, cx + i + 1, cy + 1, col);
                    ctx.fill(cx - i - 1, cy, cx - i, cy + 1, col);
                    ctx.fill(cx, cy + i, cx + 1, cy + i + 1, col);
                    ctx.fill(cx, cy - i - 1, cx + 1, cy - i, col);
                }
            }
            case "DOT" -> ctx.fill(cx - 1, cy - 1, cx + 2, cy + 2, col);
            default -> {
                for (int i = 3; i <= 7; i++) {
                    ctx.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, col);
                    ctx.fill(cx - i - 1, cy + i, cx - i, cy + i + 1, col);
                    ctx.fill(cx + i, cy - i - 1, cx + i + 1, cy - i, col);
                    ctx.fill(cx - i - 1, cy - i - 1, cx - i, cy - i, col);
                }
            }
        }
    }

    /** Custom screen-space hit VFX: no vanilla particle entities are spawned. */
    public static void renderCombatFx(DrawContext ctx, float tickProgress) {
        if (HIT_VISUALS.isEmpty()) return;
        var mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        Projector projector = Projector.create(ctx, tickProgress);
        for (HitVisual v : HIT_VISUALS) {
            var pos = v.entity.getLerpedPos(tickProgress);
            double lift = 0.45 + v.age * 0.035;
            double[] point = projector.project(pos.x, pos.y + v.entity.getHeight() * 0.55 + lift, pos.z);
            if (point == null || point[2] > 96) continue;
            double fade = Math.max(0.0, 1.0 - v.age / 18.0);
            int rgb = v.crit ? 0xFFFFC94A : 0xFF9B7CFF;
            int col = ((int)(235 * fade) << 24) | (rgb & 0x00FFFFFF);
            int cx=(int)point[0], cy=(int)point[1];
            int radius=7+v.age/2;
            for(int i=0;i<8;i++) {
                double a=i*Math.PI/4.0 + v.age*0.08;
                int ex=cx+(int)(Math.cos(a)*radius), ey=cy+(int)(Math.sin(a)*radius);
                drawLine(ctx,cx,cy,ex,ey,col);
                ctx.fill(ex-1,ey-1,ex+2,ey+2,0xCCFFFFFF);
            }
            String label = (v.crit ? "✦ " : "") + (v.damage > 0.01f ? String.format(java.util.Locale.ROOT,"-%.1f",v.damage) : "HIT");
            ctx.drawCenteredTextWithShadow(mc.textRenderer,label,cx,cy-13-v.age/2, col);
        }
    }

    private static void drawLine(DrawContext ctx,int x0,int y0,int x1,int y1,int color) {
        int steps=Math.max(Math.abs(x1-x0),Math.abs(y1-y0));
        if(steps>120) return;
        if(steps==0){ctx.fill(x0,y0,x0+1,y0+1,color);return;}
        for(int i=0;i<=steps;i++){int x=x0+(x1-x0)*i/steps,y=y0+(y1-y0)*i/steps;ctx.fill(x,y,x+2,y+2,color);}
    }
}
