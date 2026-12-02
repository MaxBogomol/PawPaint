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
        fullscreenAction.onChangeState(value -> toggleFullscreen(value, applicationWindow));

        SimpleAction canvasZoomIn = new SimpleAction("canvas-zoom-in", null);
        canvasZoomIn.onActivate(parameter -> mainWindow.getCanvasArea().zoomIn());

        SimpleAction canvasZoomOut = new SimpleAction("canvas-zoom-out", null);
        canvasZoomOut.onActivate(parameter -> mainWindow.getCanvasArea().zoomOut());

        SimpleAction canvasZoomReset = new SimpleAction("canvas-zoom-reset", null);
        canvasZoomReset.onActivate(parameter -> mainWindow.getCanvasArea().resetZoom());

        SimpleAction canvasFitToWindow = new SimpleAction("canvas-fit-to-window", null);
        canvasFitToWindow.onActivate(parameter -> mainWindow.getCanvasArea().fitCanvasToWindow());

        SimpleAction canvasFitToWindowWidth = new SimpleAction("canvas-fit-to-window-width", null);
        canvasFitToWindowWidth.onActivate(parameter -> mainWindow.getCanvasArea().fitCanvasToWindowWidth());

        SimpleAction canvasFitToWindowHeight = new SimpleAction("canvas-fit-to-window-height", null);
        canvasFitToWindowHeight.onActivate(parameter -> mainWindow.getCanvasArea().fitCanvasToWindowHeight());

        SimpleAction canvasResetPosition = new SimpleAction("canvas-reset-position", null);
        canvasResetPosition.onActivate(parameter -> mainWindow.getCanvasArea().resetPosition());

        SimpleAction canvasResetView = new SimpleAction("canvas-reset-view", null);
        canvasResetView.onActivate(parameter -> mainWindow.getCanvasArea().resetView());

        applicationWindow.addAction(fullscreenAction);
        applicationWindow.addAction(canvasZoomIn);
        applicationWindow.addAction(canvasZoomOut);
        applicationWindow.addAction(canvasZoomReset);
        applicationWindow.addAction(canvasFitToWindow);
        applicationWindow.addAction(canvasFitToWindowWidth);
        applicationWindow.addAction(canvasFitToWindowHeight);
        applicationWindow.addAction(canvasResetPosition);
        applicationWindow.addAction(canvasResetView);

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

    private void toggleFullscreen(Variant value, ApplicationWindow applicationWindow) {
        if (value != null) {
            boolean isFullscreen = value.getBoolean();
            fullscreenAction.setState(value);

            if (isFullscreen) {
                applicationWindow.fullscreen();
            } else {
                applicationWindow.unfullscreen();
            }
        }
    }
}
