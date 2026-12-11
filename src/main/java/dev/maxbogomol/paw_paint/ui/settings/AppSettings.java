package dev.maxbogomol.paw_paint.ui.settings;

public class AppSettings {
    public GeneralSettings general = new GeneralSettings();
    public AppearanceSettings appearance = new AppearanceSettings();
    public CanvasSettings canvas = new CanvasSettings();

    public void initDefault() {
        general.initDefault();
        appearance.initDefault();
    }
}
