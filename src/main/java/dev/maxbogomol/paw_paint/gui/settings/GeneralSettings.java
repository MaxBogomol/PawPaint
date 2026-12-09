package dev.maxbogomol.paw_paint.gui.settings;

import dev.maxbogomol.paw_paint.gui.language.Languages;

public class GeneralSettings {
    public String language = Languages.EN_US;

    public void initDefault() {
        language = Languages.getSystemLanguage();
    }
}
