package go.client;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Config {
    public static class Setting {
        public final String name; public int value; public final int min, max, step;
        Setting(String name, int value, int min, int max, int step) {
            this.name = name; this.value = value; this.min = min; this.max = max; this.step = step;
        }
        public void change(int dir) {
            value += dir * step;
            if (value > max) value = min;
            if (value < min) value = max;
        }
        public String label() {
            if (min == 0 && max == 1) return name + ": " + (value == 1 ? "ON" : "OFF");
            return name + ": " + value;
        }
    }

    public static class Module {
        public final String name; public boolean on; public final List<Setting> settings = new ArrayList<>();
        Module(String name, boolean on) { this.name = name; this.on = on; MODULES.add(this); }
        Module add(String n, int v, int min, int max, int step) { settings.add(new Setting(n, v, min, max, step)); return this; }
        public int get(int i) { return settings.get(i).value; }
    }

    public static final List<Module> MODULES = new ArrayList<>();
    public static final Set<String> FRIENDS = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

    public static final Module OUTLINE = new Module("BlockOutline", true).add("Width", 5, 1, 10, 1);
    public static final Module TAGS = new Module("Nametags", true).add("Armor", 1, 0, 1, 1).add("Range", 64, 16, 128, 16);
    public static final Module FASTXP = new Module("FastXP", false).add("Delay", 1, 0, 3, 1);
    public static final Module CRYSTAL = new Module("CrystalOptimizer", false);
    public static final Module FRIENDLIST = new Module("Friends", true).add("MiddleClickAdd", 1, 0, 1, 1).add("BlockHits", 1, 0, 1, 1);
    public static final Module ANTIPACK = new Module("AntiResourcePack", false);
    public static final Module NOBOUNCE = new Module("NoBounce", true);
    public static final Module RENDER = new Module("RenderOpti", true)
            .add("NoHurtcam", 1, 0, 1, 1).add("NoFire", 1, 0, 1, 1).add("NoTint", 1, 0, 1, 1).add("FastSplash", 1, 0, 1, 1);
    // Placebo: intentionally does nothing.
    public static final Module SMOOTH = new Module("SmoothBoost", false).add("Power", 100, 0, 100, 10);
    public static final Module THEME = new Module("Theme", true)
            .add("Preset", 0, 0, 4, 1).add("Red", 0, 0, 255, 15).add("Green", 255, 0, 255, 15).add("Blue", 255, 0, 255, 15);

    public static boolean render(int option) { return RENDER.on && RENDER.get(option) == 1; }

    /** Presets 0-3 are built in, 4 uses the Red/Green/Blue settings. */
    public static int accent() {
        int[] presets = {0xFF00E5FF, 0xFFFF3B6B, 0xFF39FF14, 0xFFB14CFF};
        int p = THEME.get(0);
        return p < 4 ? presets[p] : 0xFF000000 | THEME.get(1) << 16 | THEME.get(2) << 8 | THEME.get(3);
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("goclient.properties"); }

    public static void save() {
        Properties p = new Properties();
        for (Module m : MODULES) {
            p.setProperty(m.name, String.valueOf(m.on));
            for (Setting s : m.settings) p.setProperty(m.name + "." + s.name, String.valueOf(s.value));
        }
        p.setProperty("friends", String.join(",", FRIENDS));
        try (Writer w = Files.newBufferedWriter(file())) { p.store(w, "Go Client Locked"); }
        catch (IOException e) { e.printStackTrace(); }
    }

    public static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) { p.load(r); }
        catch (IOException e) { e.printStackTrace(); return; }
        for (Module m : MODULES) {
            m.on = Boolean.parseBoolean(p.getProperty(m.name, String.valueOf(m.on)));
            for (Setting s : m.settings) {
                try { s.value = Math.clamp(Integer.parseInt(p.getProperty(m.name + "." + s.name, "" + s.value)), s.min, s.max); }
                catch (NumberFormatException ignored) {}
            }
        }
        for (String f : p.getProperty("friends", "").split(",")) if (!f.isBlank()) FRIENDS.add(f);
    }
}
