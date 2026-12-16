package pl.wlotka.modzik;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
    public static final int MAX_FRIENDS = 6;
    private static final Gson GSON = new Gson();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("wlotkamodzik.json");

    public List<String> friends = new ArrayList<>();
    public double x = 0.01;
    public double y = 0.10;
    public boolean compact = true;

    static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null && c.friends != null) return c;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new Config();
    }

    void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
