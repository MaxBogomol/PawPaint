package dev.maxbogomol.paw_paint.gui.action;

import dev.maxbogomol.paw_paint.PawPaint;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import org.gnome.gio.SimpleAction;
import org.gnome.glib.Variant;
import org.gnome.gtk.Application;
import org.gnome.gtk.ApplicationWindow;

public class MainWindowActions {

    private SimpleAction fullscreenAction;

    private SimpleAction canvasFlipHorizontal;
    private SimpleAction canvasFlipVertical;

    public void create(MainWindow mainWindow) {
        PawPaint pawPaint = PawPaint.getInstance();
        Application application = pawPaint.getApplication();
        ApplicationWindow applicationWindow = mainWindow.getApplicationWindow();

        //Window
        fullscreenAction = SimpleAction.stateful("toggle-fullscreen", null, Variant.boolean_(false));
        fullscreenAction.onChangeState(value -> toggleFullscreen(value, applicationWindow));

        //Canvas
        SimpleAction canvasResetView = new SimpleAction("canvas-reset-view", null);
        canvasResetView.onActivate(parameter -> mainWindow.getCanvasArea().resetView());

        SimpleAction canvasResetPosition = new SimpleAction("canvas-reset-position", null);
        canvasResetPosition.onActivate(parameter -> mainWindow.getCanvasArea().resetPosition());

        //Zoom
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

        SimpleAction canvasZoomSet16to1 = new SimpleAction("canvas-zoom-set-16-to-1", null);
        canvasZoomSet16to1.onActivate(parameter -> mainWindow.getCanvasArea().setZoom(16.0f));

        SimpleAction canvasZoomSet8to1 = new SimpleAction("canvas-zoom-set-8-to-1", null);
        canvasZoomSet8to1.onActivate(parameter -> mainWindow.getCanvasArea().setZoom(8.0f));

        SimpleAction canvasZoomSet4to1 = new SimpleAction("canvas-zoom-set-4-to-1", null);
        canvasZoomSet4to1.onActivate(parameter -> mainWindow.getCanvasArea().setZoom(4.0f));

        SimpleAction canvasZoomSet2to1 = new SimpleAction("canvas-zoom-set-2-to-1", null);
        canvasZoomSet2to1.onActivate(parameter -> mainWindow.getCanvasArea().setZoom(2.0f));

        SimpleAction canvasZoomSet1to1 = new SimpleAction("canvas-zoom-set-1-to-1", null);
        canvasZoomSet1to1.onActivate(parameter -> mainWindow.getCanvasArea().setZoom(1.0f));

        SimpleAction canvasZoomSet1to2 = new SimpleAction("canvas-zoom-set-1-to-2", null);
        canvasZoomSet1to2.onActivate(parameter -> mainWindow.getCanvasArea().setZoom(0.5f));

        SimpleAction canvasZoomSet1to4 = new SimpleAction("canvas-zoom-set-1-to-4", null);
        canvasZoomSet1to4.onActivate(parameter -> mainWindow.getCanvasArea().setZoom(0.25f));

        SimpleAction canvasZoomSet1to8 = new SimpleAction("canvas-zoom-set-1-to-8", null);
        canvasZoomSet1to8.onActivate(parameter -> mainWindow.getCanvasArea().setZoom(0.125f));

        SimpleAction canvasZoomSet1to16 = new SimpleAction("canvas-zoom-set-1-to-16", null);
        canvasZoomSet1to16.onActivate(parameter -> mainWindow.getCanvasArea().setZoom(0.0625f));

        //Rotation
        SimpleAction canvasRotationReset = new SimpleAction("canvas-rotation-reset", null);
        canvasRotationReset.onActivate(parameter -> mainWindow.getCanvasArea().resetRotation());

        SimpleAction canvasRotateCW15 = new SimpleAction("canvas-rotate-cw-15", null);
        canvasRotateCW15.onActivate(parameter -> mainWindow.getCanvasArea().rotateBy(Math.toRadians(15f)));

        SimpleAction canvasRotateCCW15 = new SimpleAction("canvas-rotate-ccw-15", null);
        canvasRotateCCW15.onActivate(parameter -> mainWindow.getCanvasArea().rotateBy(Math.toRadians(-15f)));

        SimpleAction canvasRotateCW90 = new SimpleAction("canvas-rotate-cw-90", null);
        canvasRotateCW90.onActivate(parameter -> mainWindow.getCanvasArea().rotateBy(Math.toRadians(90f)));

        SimpleAction canvasRotateCCCW90 = new SimpleAction("canvas-rotate-ccw-90", null);
        canvasRotateCCCW90.onActivate(parameter -> mainWindow.getCanvasArea().rotateBy(Math.toRadians(-90f)));

        SimpleAction canvasRotate180 = new SimpleAction("canvas-rotate-180", null);
        canvasRotate180.onActivate(parameter -> mainWindow.getCanvasArea().rotateBy(Math.toRadians(180f)));

        SimpleAction canvasRotationSet0 = new SimpleAction("canvas-rotation-set-0", null);
        canvasRotationSet0.onActivate(parameter -> mainWindow.getCanvasArea().setRotation(Math.toRadians(0f)));

        SimpleAction canvasRotationSet90 = new SimpleAction("canvas-rotation-set-90", null);
        canvasRotationSet90.onActivate(parameter -> mainWindow.getCanvasArea().setRotation(Math.toRadians(90f)));

        SimpleAction canvasRotationSet180 = new SimpleAction("canvas-rotation-set-180", null);
        canvasRotationSet180.onActivate(parameter -> mainWindow.getCanvasArea().setRotation(Math.toRadians(180f)));

        SimpleAction canvasRotationSet270 = new SimpleAction("canvas-rotation-set-270", null);
        canvasRotationSet270.onActivate(parameter -> mainWindow.getCanvasArea().setRotation(Math.toRadians(270f)));

        //Flip
        SimpleAction canvasFlipReset = new SimpleAction("canvas-flip-reset", null);
        canvasFlipReset.onActivate(parameter -> resetFlip(mainWindow));

        canvasFlipHorizontal = SimpleAction.stateful("canvas-flip-horizontal", null, Variant.boolean_(false));
        canvasFlipHorizontal.onChangeState(value -> toggleFlipHorizontal(value, mainWindow));

        canvasFlipVertical = SimpleAction.stateful("canvas-flip-vertical", null, Variant.boolean_(false));
        canvasFlipVertical.onChangeState(value -> toggleFlipVertical(value, mainWindow));

        applicationWindow.addAction(fullscreenAction);
        applicationWindow.addAction(canvasResetView);
        applicationWindow.addAction(canvasResetPosition);
        applicationWindow.addAction(canvasZoomIn);
        applicationWindow.addAction(canvasZoomOut);
        applicationWindow.addAction(canvasZoomReset);
        applicationWindow.addAction(canvasFitToWindow);
        applicationWindow.addAction(canvasFitToWindowWidth);
        applicationWindow.addAction(canvasFitToWindowHeight);
        applicationWindow.addAction(canvasZoomSet16to1);
        applicationWindow.addAction(canvasZoomSet8to1);
        applicationWindow.addAction(canvasZoomSet4to1);
        applicationWindow.addAction(canvasZoomSet2to1);
        applicationWindow.addAction(canvasZoomSet1to1);
        applicationWindow.addAction(canvasZoomSet1to2);
        applicationWindow.addAction(canvasZoomSet1to4);
        applicationWindow.addAction(canvasZoomSet1to8);
        applicationWindow.addAction(canvasZoomSet1to16);
        applicationWindow.addAction(canvasRotationReset);
        applicationWindow.addAction(canvasRotateCW15);
        applicationWindow.addAction(canvasRotateCCW15);
        applicationWindow.addAction(canvasRotateCW90);
        applicationWindow.addAction(canvasRotateCCCW90);
        applicationWindow.addAction(canvasRotate180);
        applicationWindow.addAction(canvasRotationSet0);
        applicationWindow.addAction(canvasRotationSet90);
        applicationWindow.addAction(canvasRotationSet180);
        applicationWindow.addAction(canvasRotationSet270);
        applicationWindow.addAction(canvasFlipReset);
        applicationWindow.addAction(canvasFlipHorizontal);
        applicationWindow.addAction(canvasFlipVertical);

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

    private void resetFlip(MainWindow mainWindow) {
        canvasFlipHorizontal.setState(Variant.boolean_(false));
        canvasFlipVertical.setState(Variant.boolean_(false));
        mainWindow.getCanvasArea().resetFlip();
    }

    private void toggleFlipHorizontal(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasFlipHorizontal.setState(value);
            mainWindow.getCanvasArea().setFlipHorizontal(state);
        }
    }

    private void toggleFlipVertical(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasFlipVertical.setState(value);
            mainWindow.getCanvasArea().setFlipVertical(state);
        }
    }
}
