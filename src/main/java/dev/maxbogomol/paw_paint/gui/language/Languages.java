package dev.maxbogomol.paw_paint.gui.language;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Languages {
    public static String EN_US = "en_us";
    public static String RU_RU = "ru_ru";

    private static final List<String> languagesList = new ArrayList<>();
    private static String currentKey = EN_US;

    public static void init() {
        addLanguage(EN_US);
        addLanguage(RU_RU);
    }

    public static void addLanguage(String key) {
        languagesList.add(key);
    }

    public static void loadLanguage(String key) {
        Language.clearLoadLanguage(key);
        currentKey = key;
    }

    public static List<String> getLanguagesList() {
        return languagesList;
    }

    public static String getCurrentKey() {
        return currentKey;
    }

    public static String getSystemLanguage() {
        String language = Locale.getDefault().getLanguage();
        System.out.println(language);

        switch (language) {
            case "ru": return RU_RU;
        }
        return EN_US;
    }
}
