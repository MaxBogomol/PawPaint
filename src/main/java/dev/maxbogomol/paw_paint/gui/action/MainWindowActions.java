package dev.maxbogomol.paw_paint.gui.action;

import dev.maxbogomol.paw_paint.PawPaint;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import org.gnome.gio.SimpleAction;
import org.gnome.glib.Variant;
import org.gnome.gtk.Application;
import org.gnome.gtk.ApplicationWindow;

public class MainWindowActions {

    private SimpleAction fullscreenAction;

    public void create(MainWindow mainWindow) {
        PawPaint pawPaint = PawPaint.getInstance();
        Application application = pawPaint.getApplication();
        ApplicationWindow applicationWindow = mainWindow.getApplicationWindow();

        fullscreenAction = SimpleAction.stateful("toggle-fullscreen", null, Variant.boolean_(false));
        fullscreenAction.onChangeState(value -> {
            if (value != null) {
                boolean isFullscreen = value.getBoolean();
                fullscreenAction.setState(value);

                if (isFullscreen) {
                    applicationWindow.fullscreen();
                } else {
                    applicationWindow.unfullscreen();
                }
            }
        });

        applicationWindow.addAction(fullscreenAction);

        applicationWindow.onNotify("fullscreened", _ -> {
            boolean isFullscreen = applicationWindow.isFullscreen();
            Variant state = fullscreenAction.getState();
            if (state != null && state.getBoolean() != isFullscreen) {
                fullscreenAction.setState(Variant.boolean_(isFullscreen));
            }

            if (!isFullscreen) {
                mainWindow.setMenuHeaderMode();
            } else {
                mainWindow.setMenuWindowMode();
            }
        });

        application.setAccelsForAction("win.toggle-fullscreen", new String[]{"F11"});
    }
}
