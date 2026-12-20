package pl.creators.totempop;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TotemPopConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    public static TotemPopConfig INSTANCE = new TotemPopConfig();

    /** Nazwa z enuma TotemAnimation. */
    public String animation = "VANILLA";
    /** Mnożnik prędkości animacji (1.0 = vanilla, 2 sekundy). */
    public float speed = 1.0f;
    /** Rozmiar totemu w % (100 = normalny). */
    public int size = 100;
    /** Głośność dźwięku w %. */
    public int volume = 100;
    /** true = piosenka gra do końca, false = urywa się razem z animacją. */
    public boolean playFullSong = true;
    /** true = nowy pop zatrzymuje poprzednią piosenkę. */
    public boolean stopPrevious = true;
    /** Włączone dźwięki (id). Kilka włączonych = losowy przy każdym popie. Pusto = dźwięk vanilla. */
    public List<String> enabledSounds = new ArrayList<>();
    /** Nazwy własnych dźwięków custom1..custom8 widoczne w menu. */
    public Map<String, String> customNames = new LinkedHashMap<>();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("creators_totempop.json");
    }

    public static void load() {
        TotemPopConfig cfg = null;
        Path p = path();
        if (Files.exists(p)) {
            try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
                cfg = GSON.fromJson(r, TotemPopConfig.class);
            } catch (Exception e) {
                System.err.println("[CreatorS Totem Pop] Nie udało się wczytać configu: " + e);
            }
        }
        if (cfg == null) cfg = new TotemPopConfig();
        if (cfg.enabledSounds == null) cfg.enabledSounds = new ArrayList<>();
        if (cfg.customNames == null) cfg.customNames = new LinkedHashMap<>();
        for (int i = 1; i <= TotemSounds.CUSTOM_SLOTS; i++) {
            cfg.customNames.putIfAbsent("custom" + i, "Własny " + i);
        }
        if (cfg.speed <= 0) cfg.speed = 1.0f;
        if (cfg.size <= 0) cfg.size = 100;
        INSTANCE = cfg;
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(path().getParent());
            try (Writer w = Files.newBufferedWriter(path(), StandardCharsets.UTF_8)) {
                GSON.toJson(INSTANCE, w);
            }
        } catch (Exception e) {
            System.err.println("[CreatorS Totem Pop] Nie udało się zapisać configu: " + e);
        }
    }
}
