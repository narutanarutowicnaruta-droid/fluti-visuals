package dev.fluti.visuals.feature;

import dev.fluti.visuals.config.ConfigManager;
import dev.fluti.visuals.mixin.MinecraftClientAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

/**
 * Перемикач офлайн-нікнеймів: до чотирьох додаткових імен плюс основний профіль лаунчера.
 * Не створює Microsoft/Mojang-акаунти та не обходить авторизацію online-mode серверів.
 * Зберігаються лише нікнейми, паролі й токени не читаються та не записуються.
 */
public final class Accounts {
    public static final int MAX = 4;
    private static Session original;

    private Accounts() {}

    private static MinecraftClient mc() { return MinecraftClient.getInstance(); }

    private static void remember() {
        if (original == null && mc() != null) original = mc().getSession();
    }

    public static String originalName() {
        remember();
        return original == null ? mc().getSession().getUsername() : original.getUsername();
    }

    public static String currentName() { return mc().getSession().getUsername(); }

    public static boolean originalActive() {
        remember();
        return original == null || mc().getSession() == original;
    }

    public static boolean valid(String n) { return n != null && n.matches("[A-Za-z0-9_]{3,16}"); }

    /** 0 = додано, 1 = неправильний нік, 2 = ліміт, 3 = дублікат або основний нік. */
    public static int add(String name) {
        String n = name == null ? "" : name.trim();
        if (!valid(n)) return 1;
        var list = ConfigManager.get().accounts;
        if (list == null) ConfigManager.get().accounts = list = new java.util.ArrayList<>();
        if (list.size() >= MAX) return 2;
        if (n.equalsIgnoreCase(originalName())) return 3;
        for (String s : list) if (s != null && s.equalsIgnoreCase(n)) return 3;
        list.add(n);
        ConfigManager.save();
        return 0;
    }

    public static void remove(String name) {
        if (name == null) return;
        var c = ConfigManager.get();
        if (c.accounts == null) return;
        c.accounts.removeIf(s -> s != null && s.equalsIgnoreCase(name));
        if (name.equalsIgnoreCase(c.activeAccount == null ? "" : c.activeAccount)) useOriginal();
        ConfigManager.save();
    }

    public static void use(String name) {
        if (!valid(name)) return;
        remember();
        if (original == null) return;
        UUID id = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
        ((MinecraftClientAccessor) (Object) mc()).fluti$setSession(
                new Session(name, id, "0", Optional.empty(), Optional.empty()));
        ConfigManager.get().activeAccount = name;
        ConfigManager.save();
    }

    public static void useOriginal() {
        remember();
        if (original == null) return;
        ((MinecraftClientAccessor) (Object) mc()).fluti$setSession(original);
        ConfigManager.get().activeAccount = "";
        ConfigManager.save();
    }

    /** Після запуску гри відновлює останній вибраний додатковий нік. */
    public static void restore() {
        var c = ConfigManager.get();
        if (c.accounts == null) return;
        String active = c.activeAccount == null ? "" : c.activeAccount;
        if (!active.isEmpty()) {
            for (String account : c.accounts) {
                if (account != null && account.equalsIgnoreCase(active)) { use(account); return; }
            }
        }
    }
}
