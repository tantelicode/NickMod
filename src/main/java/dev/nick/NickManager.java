package dev.nick;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Holds UUID -> nickname. The integrated server and the client run in the same JVM
 * in singleplayer, so both sides read this one map. Saved to config/nick-names.json.
 */
public final class NickManager {
    private static final Map<UUID, String> NICKS = new ConcurrentHashMap<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, String>>() {}.getType();

    private NickManager() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("nick-names.json");
    }

    public static String get(UUID id) {
        return NICKS.get(id);
    }

    public static void set(UUID id, String nick) {
        NICKS.put(id, nick);
        save();
    }

    public static void reset(UUID id) {
        NICKS.remove(id);
        save();
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        try {
            Map<String, String> raw = GSON.fromJson(Files.readString(f), MAP_TYPE);
            if (raw == null) return;
            raw.forEach((k, v) -> {
                try {
                    NICKS.put(UUID.fromString(k), v);
                } catch (IllegalArgumentException ignored) {
                }
            });
        } catch (Exception e) {
            System.err.println("[nick] Could not read " + f + ": " + e);
        }
    }

    private static void save() {
        Map<String, String> raw = new HashMap<>();
        NICKS.forEach((k, v) -> raw.put(k.toString(), v));
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), GSON.toJson(raw));
        } catch (IOException e) {
            System.err.println("[nick] Could not write " + file() + ": " + e);
        }
    }
}
