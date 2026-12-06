package dev.maxbogomol.paw_paint.gui.language;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Language {
    public static final String DEFAULT = "en_us";
    private static final Gson GSON = new Gson();

    private static Language instance = new Language();

    private static Map<String, String> map = new HashMap<>();

    public static Language getInstance() {
        return instance;
    }

    public static Map<String, String> getMap() {
        return map;
    }

    public String getOrDefault(String key) {
        return map.getOrDefault(key, key);
    }

    public boolean has(String key) {
        return map.containsKey(key);
    }

    public static void loadFromJson(JsonObject jsonObject) {
        for(Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            map.put(entry.getKey(), entry.getValue().getAsString());
        }
    }

    public static void loadFromJson(String json) {
        JsonObject jsonObject = GSON.fromJson(json, JsonObject.class);
        loadFromJson(jsonObject);
    }

    public static void loadFromJson(InputStream inputStream) {
        JsonObject jsonObject = GSON.fromJson(new InputStreamReader(inputStream, StandardCharsets.UTF_8), JsonObject.class);
        loadFromJson(jsonObject);
    }

    public static void parseTranslations(String languagePath) {
        try (InputStream inputStream = Language.class.getResourceAsStream(languagePath)) {
            loadFromJson(inputStream);
        } catch (IOException e) {

        }
    }

    public static void loadLanguage(String languageKey) {
        parseTranslations("/lang/" + languageKey + ".json");
    }

    public static void loadDefault() {
        loadLanguage(DEFAULT);
    }

    public static void clearLoadLanguage(String languageKey) {
        map.clear();
        loadDefault();
        if (!languageKey.equals(DEFAULT)) loadLanguage(languageKey);
    }
}
