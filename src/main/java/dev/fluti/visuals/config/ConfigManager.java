package dev.fluti.visuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.fluti.visuals.FlutiClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fluti/config.json");
    private static FlutiConfig cfg = new FlutiConfig();

    private ConfigManager() {}
    public static FlutiConfig get() { return cfg; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                try {
                    FlutiConfig loaded = GSON.fromJson(Files.readString(FILE), FlutiConfig.class);
                    if (loaded != null) cfg = loaded;
                } catch (Exception parseError) {
                    FlutiClient.LOG.warn("Config is damaged; keeping a backup and loading defaults", parseError);
                    Path backup = FILE.resolveSibling("config.json.broken");
                    Files.copy(FILE, backup, StandardCopyOption.REPLACE_EXISTING);
                    cfg = new FlutiConfig();
                }
            }
        } catch (Exception e) {
            FlutiClient.LOG.warn("Config load failed, using defaults", e);
            cfg = new FlutiConfig();
        }
        sanitize();
        save();
    }

    /** Захист від null/дублікатів/старих конфігів і некоректного списку акаунтів. */
    private static void sanitize() {
        if (cfg.accounts == null) cfg.accounts = new ArrayList<>();
        HashSet<String> seen = new HashSet<>();
        cfg.accounts.removeIf(name -> {
            if (name == null || !name.matches("[A-Za-z0-9_]{3,16}")) return true;
            String key = name.toLowerCase(Locale.ROOT);
            return !seen.add(key);
        });
        if (cfg.accounts.size() > 4) cfg.accounts = new ArrayList<>(cfg.accounts.subList(0, 4));
        if (cfg.activeAccount == null || cfg.accounts.stream().noneMatch(a -> a.equalsIgnoreCase(cfg.activeAccount)))
            cfg.activeAccount = "";
        if (cfg.waypoints == null) cfg.waypoints = new ArrayList<>();
        if (cfg.macros == null) cfg.macros = new ArrayList<>();
    }

    public static void save() {
        Path temp = FILE.resolveSibling("config.json.tmp");
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(temp, GSON.toJson(cfg));
            try {
                Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            FlutiClient.LOG.warn("Config save failed", e);
            try { Files.deleteIfExists(temp); } catch (IOException ignored) { }
        }
    }
}
