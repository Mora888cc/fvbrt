package visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class Config {
    public enum Module {
        WATERMARK("Водяной знак"), INFO("FPS и координаты"), KEYS("Клавиши WASD"),
        ARMOR("Броня"), CROSSHAIR("Точка прицела"), TARGET("Инфо о цели"),
        HIT("Эффекты удара"), TRAIL("След за игроком"), RAINBOW("Радужный цвет");

        public final String title;
        public boolean on = true;
        Module(String title) { this.title = title; }
    }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("visuals.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            Properties p = new Properties();
            p.load(r);
            for (Module m : Module.values()) m.on = Boolean.parseBoolean(p.getProperty(m.name(), "true"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Module.values()) p.setProperty(m.name(), String.valueOf(m.on));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Visuals");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
