package dev.maxbogomol.paw_paint.ui.action;

import dev.maxbogomol.paw_paint.ui.PawPaint;
import dev.maxbogomol.paw_paint.ui.window.MainWindow;
import dev.maxbogomol.paw_paint.ui.window.dock_window.DockWindow;
import org.gnome.gio.SimpleAction;
import org.gnome.glib.Variant;
import org.gnome.gtk.ApplicationWindow;
import org.javagi.glib.types.VariantTypes;

import java.util.List;

public class MainWindowWindowActions {
    private final MainWindow mainWindow;

    private SimpleAction activateMainWindowAction;

    private SimpleAction activateDockWindowAction;

    public MainWindowWindowActions(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
    }

    public void init() {
        ApplicationWindow applicationWindow = mainWindow.getApplicationWindow();

        registerAction(applicationWindow, "new-window", () -> PawPaint.getInstance().createNewWindow());

        activateMainWindowAction = new SimpleAction("activate-main-window", VariantTypes.INT32);
        activateMainWindowAction.onActivate(this::activateMainWindow);

        activateDockWindowAction = new SimpleAction("activate-dock-window", VariantTypes.INT32);
        activateDockWindowAction.onActivate(this::activateDockWindow);

        applicationWindow.addAction(activateMainWindowAction);
        applicationWindow.addAction(activateDockWindowAction);
    }


    private void registerAction(ApplicationWindow applicationWindow, String name, Runnable callback) {
        SimpleAction action = new SimpleAction(name, null);
        action.onActivate(parameter -> callback.run());
        applicationWindow.addAction(action);
    }

    private void activateMainWindow(Variant parameter) {
        if (parameter != null) {
            int index = parameter.getInt32();
            List<MainWindow> mainWindows = PawPaint.getInstance().getMainWindows();
            MainWindow mainWindow = mainWindows.get(index);
            if (mainWindow != null) {
                mainWindow.getApplicationWindow().present();
            }
        }
    }

    private void activateDockWindow(Variant parameter) {
        if (parameter != null) {
            int index = parameter.getInt32();
            List<DockWindow> dockWindows = mainWindow.getFloatingDockWindows();
            DockWindow dockWindow = dockWindows.get(index);
            if (dockWindow != null) {
                dockWindow.getWindow().present();
            }
        }
    }
}
