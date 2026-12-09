package dev.maxbogomol.paw_paint.gui.settings;

import java.util.Locale;

public class AppearanceSettings {
    public MenuPosition menuPosition = MenuPosition.WINDOW;
    public MenuLayout menuLayout = MenuLayout.EXPANDED;
    public MenuStyle menuStyle = MenuStyle.ICONS;
    public boolean moveMenuToWindowInFullscreen = true;

    public DialogActionButtons dialogActionButtons = DialogActionButtons.HEADER;

    public void initDefault() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) {
            dialogActionButtons = DialogActionButtons.BOTTOM;
        }
    }

    public enum MenuPosition implements NamedSettingEnum {
        HEADER("header"),
        WINDOW("window");

        private final String name;

        MenuPosition(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        public static MenuPosition of(String name) {
            switch(name) {
                case "header" -> {
                    return HEADER;
                }
                case "window" -> {
                    return WINDOW;
                }
            }
            return HEADER;
        }
    }

    public enum MenuLayout implements NamedSettingEnum {
        EXPANDED("expanded"),
        COMPACT("compact");

        private final String name;

        MenuLayout(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        public static MenuLayout of(String name) {
            switch(name) {
                case "expanded" -> {
                    return EXPANDED;
                }
                case "compact" -> {
                    return COMPACT;
                }
            }
            return EXPANDED;
        }
    }

    public enum MenuStyle implements NamedSettingEnum {
        TEXT("text"),
        ICONS("icons");

        private final String name;

        MenuStyle(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        public static MenuStyle of(String name) {
            switch(name) {
                case "text" -> {
                    return TEXT;
                }
                case "icons" -> {
                    return ICONS;
                }
            }
            return ICONS;
        }
    }

    public enum DialogActionButtons implements NamedSettingEnum {
        HEADER("header"),
        BOTTOM("bottom");

        private final String name;

        DialogActionButtons(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        public static DialogActionButtons of(String name) {
            switch(name) {
                case "header" -> {
                    return HEADER;
                }
                case "bottom" -> {
                    return BOTTOM;
                }
            }
            return HEADER;
        }
    }
}
