package dev.maxbogomol.paw_paint.ui.settings;

import dev.maxbogomol.paw_paint.ui.language.Languages;

public class GeneralSettings {
    public String language = Languages.EN_US;

    public void initDefault() {
        language = Languages.getSystemLanguage();
    }
}
