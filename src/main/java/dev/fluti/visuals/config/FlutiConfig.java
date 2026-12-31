package dev.fluti.visuals.config;

import java.util.ArrayList;
import java.util.List;

public class FlutiConfig {
    // ---- Visuals ----
    public String glintColor = "DEFAULT";
    public boolean hitmarkers = true;
    public String hitmarkerColor = "WHITE";
    public String hitmarkerStyle = "X";        // X, PLUS, DOT
    public String hitParticles = "OFF";        // на кожен удар
    public String critParticles = "OFF";       // на крит
    public String killBeam = "OFF";            // OFF, LIGHTNING, BLUE, CYAN, GOLD, RED, GREEN, PURPLE, WHITE
    public String killBurst = "OFF";           // OFF, TOTEM, FIREWORK, HEARTS, SOUL, EXPLOSION, SMOKE, STARS
    // Предмети в руках (крім блоків)
    public boolean heldEnabled = false;
    public String heldPreset = "DEFAULT";
    public float hx, hy, hz, hrx, hry, hrz;
    public float hscale = 1f;
    // ---- Audio ----
    public String hitSound = "OFF";            // пресет або FILE:назва.ogg
    public String killSound = "OFF";
    public float soundVolume = 1.0f, hitPitch = 1.0f, killPitch = 1.0f;
    public boolean guiSounds = true;
    // ---- Creator ----
    public boolean cinematic = false;
    public float cinematicSmooth = 0.15f;
    public boolean maskPasswords = true;
    public boolean greenScreen = false;
    public String song = "";
    public boolean lyricsOn = true;
    public float songVolume = 0.8f;
    public float lyricsY = 48f;
    // ---- Settings ----
    public String lang = "uk";                 // uk, ru, en, pl
    public String theme = "PURPLE";
    public boolean freelook = true;
    public int freelookKey = 342;              // Left Alt
    public String markColor = "BLUE";          // BLUE, CYAN, PURPLE, PINK, GOLD, GREEN, RED, WHITE, AUTO
    public String markFx = "ALL";              // OFF, GLOW, PULSE, ORBIT, ALL
    public String profile = "Default";
    public int clipKey = 297;                  // F8
    public boolean zoomEnabled = true;
    public int zoomKey = 67;                   // C
    public float zoomFactor = 2.5f;
    public String armorWarn = "OFF";
    public float hudOpacity = 0.5f;
    public boolean hudSnap = true;
    public String trail = "OFF", halo = "OFF", stepFx = "OFF", jumpRing = "OFF", totemFx = "OFF";
    public String vignette = "OFF", tint = "OFF", weather = "OFF", sky = "OFF";
    public List<String> accounts = new ArrayList<>();
    public String activeAccount = "";
    public int joinDelay = 40;                 // тіків (40 = 2 секунди) до авто-команд після входу
    public HudCfg info = new HudCfg(true, 190, 4);
    public HudCfg cps = new HudCfg(false, 6, 260);
    public HudCfg biome = new HudCfg(false, 6, 290);
    public HudCfg cooldown = new HudCfg(false, 6, 320);
    public HudCfg target = new HudCfg(false, 300, 120);
    public boolean wmFps = true, wmPing = true, wmCoords = false, wmTime = false;
    public float lyricsScale = 3f;
    public float hitMaxSec = 0.8f, killMaxSec = 1.6f;
    public int profileKey = -1;
    public boolean swordSkin = false;
    public String swordModel = "METKA";      // METKA, CATANA
    public String swordTarget = "DIAMOND";
    public String hat = "OFF", hatColor = "STRAW", headRing = "OFF", wings = "OFF";
    public float hatScale = 1f, ringScale = 1f;
    public boolean god = false;
    public boolean customLobby = true;
    public String lyricsMode = "WORLD";
    public float lyricsDist = 9f, lyricsWSize = 1f, lyricsScatter = 0.7f, lyricsGlowStr = 0.9f, lyricsOffset = 0f;
    public boolean lyricsGlow = true, lyricsShadow = true;
    public int musicNextKey = 77, musicMenuKey = -1;   // M = наступна пісня, 0 = меню музики
    public int lyricsColor = 0xFFFFFF;
    public boolean nowPlaying = true, musicAuto = true;
    public HudCfg keys = new HudCfg(false, 6, 350);
    public boolean showMarks = true;
    public boolean markDist = true;
    public List<Waypoint> waypoints = new ArrayList<>();
    // ---- Utilities ----
    public List<Macro> macros = new ArrayList<>();
    public HudCfg armor = new HudCfg(true, 6, 6);
    public HudCfg potions = new HudCfg(true, 6, 70);
    public HudCfg ping = new HudCfg(true, 6, 130);
    public HudCfg stats = new HudCfg(false, 6, 160);
    public HudCfg fps = new HudCfg(false, 6, 200);
    public HudCfg coords = new HudCfg(false, 6, 230);

    public static class Macro {
        public String command;
        public int key = -1;
        public transient boolean down;
        public boolean onJoin;
        public Macro(String command, int key) { this.command = command; this.key = key; }
    }

    public static class Waypoint {
        public String name, dim, server;
        public String type = "NORMAL";
        public double x, y, z;
        public int color;
    }

    public static class HudCfg {
        public boolean enabled; public int x, y;
        public HudCfg(boolean enabled, int x, int y) { this.enabled = enabled; this.x = x; this.y = y; }
    }

    // ---- 0.7.0 Cosmetics & Visuals ----
    public int wingColor = 0xDDE8FF;
    public float wingScale = 1.0f;
    public float wingFlapSpeed = 1.0f;
    public int haloColor = 0xFFD166;
    public float haloRadius = 0.42f;
    public float haloSpeed = 1.5f;

    // ---- 0.7.0 Custom FX ----
    public int fxColor = 0x5CE1E6;
    public float fxSize = 1.0f;
    public float fxSpeed = 1.0f;
    public int fxCount = 12;
    public float fxLifetime = 0.65f;
    public float fxAlpha = 0.9f;
    public boolean fxGlow = true;
    public int fxMaxTotal = 600;

    // ---- 0.7.0 Sound FX Controls ----
    public boolean soundHitEnabled = true;
    public boolean soundHurtEnabled = true;
    public boolean soundCritEnabled = true;
    public boolean soundKillEnabled = true;
    public boolean soundBeamEnabled = true;
    public boolean soundBeamHitEnabled = true;
    public long soundCooldownMs = 80L;

    // ---- 0.7.0 Waypoints & Trap Markers ----
    public String activeWaypointType = "NORMAL"; // NORMAL or TRAP
    public int trapColor = 0x38BDF8;
    public String trapColorMode = "CYAN";
    public float trapAlpha = 0.35f;
    public boolean trapThroughWalls = true;

    // ---- 0.7.0 Night Vision ----
    public boolean nightVision = false;

    // ---- 0.7.0 Music Player ----
    public String musicPlaylist = "WINTER_NEW_YEAR"; // WINTER_NEW_YEAR, SUMMER, HALLOWEEN, CUSTOM
    public boolean musicPaused = false;
    public float musicVolume = 0.75f;
    public int musicTrackIndex = 0;

    // ---- 0.7.0 Models, friends and auction shortcut ----
    public String selectedModel = "HEADBAND";
    public boolean headbandEnabled = false;
    public float headbandScale = 1.0f;
    public float headbandX = 0.0f;
    public float headbandY = 0.0f;
    public float headbandZ = 0.0f;
    public float headbandRotation = 0.0f;
    public List<String> friends = new ArrayList<>();
    // Server-specific command template. Use {item} as the held item's registry id.
    public String auctionCommand = "/ah search {item}";
    public int auctionKey = 48; // GLFW_KEY_0
}
