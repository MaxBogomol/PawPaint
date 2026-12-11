package dev.maxbogomol.paw_paint.ui.action;

import dev.maxbogomol.paw_paint.ui.window.MainWindow;
import dev.maxbogomol.paw_paint.ui.window.SettingsWindow;
import org.gnome.gio.SimpleAction;
import org.gnome.gtk.ApplicationWindow;

public class MainWindowSettingActions {
    private final MainWindow mainWindow;

    public MainWindowSettingActions(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
    }

    public void init() {
        ApplicationWindow applicationWindow = mainWindow.getApplicationWindow();

        registerAction(applicationWindow, "open-settings", () -> new SettingsWindow(mainWindow));
    }

    private void registerAction(ApplicationWindow applicationWindow, String name, Runnable callback) {
        SimpleAction action = new SimpleAction(name, null);
        action.onActivate(parameter -> callback.run());
        applicationWindow.addAction(action);
    }
}
