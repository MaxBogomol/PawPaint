package dev.maxbogomol.paw_paint.gui.settings;

import java.util.Locale;

public class AppearanceSettings {
    public MainWindowMenuPosition mainWindowMenuPosition = MainWindowMenuPosition.WINDOW;
    public MainWindowMenuLayout mainWindowMenuLayout = MainWindowMenuLayout.EXPANDED;
    public MainWindowMenuStyle mainWindowMenuStyle = MainWindowMenuStyle.ICONS;

    public DialogActionButtons dialogActionButtons = DialogActionButtons.HEADER;

    public void initDefault() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) {
            dialogActionButtons = DialogActionButtons.BOTTOM;
        }
    }

    public enum MainWindowMenuPosition implements NamedSettingEnum {
        HEADER("header"),
        WINDOW("window");

        private final String name;

        MainWindowMenuPosition(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    public enum MainWindowMenuLayout implements NamedSettingEnum {
        EXPANDED("expanded"),
        COMPACT("compact");

        private final String name;

        MainWindowMenuLayout(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    public enum MainWindowMenuStyle implements NamedSettingEnum {
        TEXT("text"),
        ICONS("icons");


        private final String name;

        MainWindowMenuStyle(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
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
    }
}
