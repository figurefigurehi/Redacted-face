package dev.facecensor;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public enum Mode { BAR, GLITCH, BLUR }

    public boolean enabled = true;
    public Mode mode = Mode.BAR;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("facecensor.json");
    public static Config INSTANCE = load();

    private static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (c != null && c.mode != null) return c;
        } catch (Exception ignored) {}
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (Exception e) {
            System.err.println("[FaceCensor] Save failed: " + e.getMessage());
        }
    }
}
