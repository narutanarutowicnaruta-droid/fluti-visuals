package dev.fluti.visuals.feature;

import dev.fluti.visuals.config.ConfigManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Вбудований плеєр 0.7.0 із сезонними плейлистами та імпортом локальних файлів користувача.
 * Комерційна музика в комплект не входить.
 */
public final class MusicPlayerManager {
    public static final List<String> PLAYLISTS = List.of(
            "WINTER_NEW_YEAR", "SUMMER", "HALLOWEEN", "CUSTOM"
    );

    private MusicPlayerManager() {}

    public static Path musicRoot() {
        return FabricLoader.getInstance().getConfigDir().resolve("fluti/music");
    }

    public static Path playlistDir(String playlist) {
        return musicRoot().resolve(playlist.toLowerCase(Locale.ROOT));
    }

    public static void ensureDirs() {
        for (String pl : PLAYLISTS) {
            try {
                Files.createDirectories(playlistDir(pl));
            } catch (IOException ignored) {}
        }
    }

    public static List<Path> tracks(String playlist) {
        ensureDirs();
        List<Path> out = new ArrayList<>();
        Path dir = playlistDir(playlist);
        if (!Files.isDirectory(dir)) return out;
        try (var stream = Files.list(dir)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> {
                      String n = p.getFileName().toString().toLowerCase(Locale.ROOT);
                      return n.endsWith(".ogg") || n.endsWith(".mp3") || n.endsWith(".wav");
                  })
                  .sorted()
                  .forEach(out::add);
        } catch (IOException ignored) {}
        return out;
    }

    public static String currentTrackName() {
        var cfg = ConfigManager.get();
        List<Path> list = tracks(cfg.musicPlaylist);
        if (list.isEmpty()) return "—";
        int idx = Math.floorMod(cfg.musicTrackIndex, list.size());
        return list.get(idx).getFileName().toString();
    }

    public static void nextTrack() {
        var cfg = ConfigManager.get();
        List<Path> list = tracks(cfg.musicPlaylist);
        if (list.isEmpty()) return;
        cfg.musicTrackIndex = (cfg.musicTrackIndex + 1) % list.size();
        ConfigManager.save();
    }

    public static void prevTrack() {
        var cfg = ConfigManager.get();
        List<Path> list = tracks(cfg.musicPlaylist);
        if (list.isEmpty()) return;
        cfg.musicTrackIndex = Math.floorMod(cfg.musicTrackIndex - 1, list.size());
        ConfigManager.save();
    }
}
