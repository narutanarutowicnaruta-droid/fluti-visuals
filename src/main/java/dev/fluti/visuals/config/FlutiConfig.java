
package dev.fluti.visuals.config;

import java.util.ArrayList;
import java.util.List;

public class FlutiConfig {
    // ---- Visuals ----
    public String glintColor = "DEFAULT";
    public boolean hitmarkers = true;
    public String hitmarkerColor = "WHITE";
    public String hitmarkerStyle = "X";
    public String hitParticles = "OFF";
    public String critParticles = "OFF";
    public String killBeam = "OFF";
    public String killBurst = "OFF";

    // Held items
    public boolean heldEnabled = false;
    public String heldPreset = "DEFAULT";
    public float hx, hy, hz, hrx, hry, hrz;
    public float hscale = 1f;

    // ---- Audio ----
    public String hitSound = "OFF";
    public String killSound = "OFF";
    public float soundVolume = 1.0f;
    public float hitPitch = 1.0f;
    public float killPitch = 1.0f;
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
    public String lang = "uk";
    public String theme = "PURPLE";
    public boolean freelook = true;
    public int freelookKey = 342;
    public String markColor = "BLUE";
    public String markFx = "ALL";
    public String profile = "Default";
    public int clipKey = 297;
    public boolean zoomEnabled = true;
    public int zoomKey = 67;
    public float zoomFactor = 2.5f;
    public String armorWarn = "OFF";
    public float hudOpacity = 0.5f;
    public boolean hudSnap = true;

    public String trail = "OFF";
    public String halo = "OFF";
    public String stepFx = "OFF";
    public String jumpRing = "OFF";
    public String totemFx = "OFF";

    public String vignette = "OFF";
    public String tint = "OFF";
    public String weather = "OFF";
    public String sky = "OFF";

    public List<String> accounts = new ArrayList<>();
    public String activeAccount = "";
    public int joinDelay = 40;

    public HudCfg info = new HudCfg(true, 190, 4);
    public HudCfg cps = new HudCfg(false, 6, 260);
    public HudCfg biome = new HudCfg(false, 6, 290);
    public HudCfg cooldown = new HudCfg(false, 6, 320);
    public HudCfg target = new HudCfg(false, 300, 120);

    public boolean wmFps = true;
    public boolean wmPing = true;
    public boolean wmCoords = false;
    public boolean wmTime = false;

    public float lyricsScale = 3f;
    public float hitMaxSec = 0.8f;
    public float killMaxSec = 1.6f;
    public int profileKey = -1;

    public boolean swordSkin = false;
    public String swordModel = "METKA";
    public String swordTarget = "DIAMOND";

    public String hat = "OFF";
    public String hatColor = "STRAW";
    public String headRing = "OFF";
    public String wings = "OFF";

    public float hatScale = 1f;
    public float ringScale = 1f;

    public boolean god = false;
    public boolean customLobby = true;
    public String lyricsMode = "WORLD";

    public float lyricsDist = 9f;
    public float lyricsWSize = 1f;
    public float lyricsScatter = 0.7f;
    public float lyricsGlowStr = 0.9f;
    public float lyricsOffset = 0f;

    public boolean lyricsGlow = true;
    public boolean lyricsShadow = true;

    public int musicNextKey = 77;
    public int musicMenuKey = 48;
    public int lyricsColor = 0xFFFFFF;

    public boolean nowPlaying = true;
    public boolean musicAuto = true;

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

        public Macro(String command, int key) {
            this.command = command;
            this.key = key;
        }
    }

    public static class Waypoint {
        public String name;
        public String dim;
        public String server;
        public double x, y, z;
        public int color;
    }

    public static class HudCfg {
        public boolean enabled;
        public int x, y;

        public HudCfg(boolean enabled, int x, int y) {
            this.enabled = enabled;
            this.x = x;
            this.y = y;
        }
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
    public String activeWaypointType = "NORMAL";
    public int trapColor = 0x38BDF8;
    public float trapAlpha = 0.35f;
    public boolean trapThroughWalls = true;

    // ---- 0.7.0 Night Vision ----
    public boolean nightVision = false;

    // ---- 0.7.0 Music Player ----
    public String musicPlaylist = "WINTER_NEW_YEAR";
    public boolean musicPaused = false;
    public float musicVolume = 0.75f;
    public int musicTrackIndex = 0;
}
