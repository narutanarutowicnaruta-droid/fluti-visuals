package dev.fluti.visuals.feature;

import dev.fluti.visuals.config.ConfigManager;
import dev.fluti.visuals.mixin.MinecraftClientAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

/**
 * Перемикач нікнеймів (до 4). Працює лише на серверах без авторизації Mojang (offline-режим).
 * Паролі й токени не зберігаються: тільки нік. «Лаунчерний» акаунт можна повернути в будь-який момент.
 */
public final class Accounts {
    public static final int MAX = 4;
    private static Session original;

    private Accounts() {}

    private static MinecraftClient mc() { return MinecraftClient.getInstance(); }

    private static void remember() { if (original == null) original = mc().getSession(); }

    public static String originalName() { remember(); return original.getUsername(); }

    public static String currentName() { return mc().getSession().getUsername(); }

    public static boolean originalActive() { remember(); return mc().getSession() == original; }

    public static boolean valid(String n) { return n != null && n.matches("[A-Za-z0-9_]{3,16}"); }

    /** 0 = додано, 1 = поганий нік, 2 = вже 4 акаунти, 3 = такий нік уже є. */
    public static int add(String name) {
        String n = name == null ? "" : name.trim();
        if (!valid(n)) return 1;
        var list = ConfigManager.get().accounts;
        if (list.size() >= MAX) return 2;
        for (String s : list) if (s.equalsIgnoreCase(n)) return 3;
        list.add(n);
        ConfigManager.save();
        return 0;
    }

    public static void remove(String name) {
        var c = ConfigManager.get();
        c.accounts.remove(name);
        if (name.equals(c.activeAccount)) useOriginal();
        ConfigManager.save();
    }

    public static void use(String name) {
        remember();
        UUID id = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
        ((MinecraftClientAccessor) (Object) mc()).fluti$setSession(new Session(name, id, "0", Optional.empty(), Optional.empty()));
        ConfigManager.get().activeAccount = name;
        ConfigManager.save();
    }

    public static void useOriginal() {
        remember();
        ((MinecraftClientAccessor) (Object) mc()).fluti$setSession(original);
        ConfigManager.get().activeAccount = "";
        ConfigManager.save();
    }

    /** Після запуску гри повертає останній вибраний нік. */
    public static void restore() {
        var c = ConfigManager.get();
        if (c.activeAccount != null && !c.activeAccount.isEmpty() && c.accounts.contains(c.activeAccount)) use(c.activeAccount);
    }
}
