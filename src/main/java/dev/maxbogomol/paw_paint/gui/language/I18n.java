package dev.maxbogomol.paw_paint.gui.language;

public class I18n {
    private static final Language language = Language.getInstance();

    public static String get(String translationKey, Object... parameters) {
        String string = language.getOrDefault(translationKey);
        return String.format(string, parameters);
    }

    public static boolean exists(String key) {
        return language.has(key);
    }
}
