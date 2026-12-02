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

    private SimpleAction canvasShowTiles;

    private SimpleAction canvasShowGrid;
    private SimpleAction canvasBoldGridLines;

    public void create(MainWindow mainWindow) {
        PawPaint pawPaint = PawPaint.getInstance();
        Application application = pawPaint.getApplication();
        ApplicationWindow applicationWindow = mainWindow.getApplicationWindow();

        //Window
        fullscreenAction = SimpleAction.stateful("toggle-fullscreen", null, Variant.boolean_(false));
        fullscreenAction.onChangeState(value -> toggleFullscreen(value, applicationWindow));

        //Canvas
        registerAction(applicationWindow, "canvas-reset-view", () -> resetView(mainWindow));

        //Position
        registerAction(applicationWindow, "canvas-reset-position", () -> mainWindow.getCanvasArea().resetPosition());

        //Zoom
        registerAction(applicationWindow, "canvas-zoom-reset", () -> mainWindow.getCanvasArea().resetZoom());
        registerAction(applicationWindow, "canvas-zoom-in", () -> mainWindow.getCanvasArea().zoomIn());
        registerAction(applicationWindow, "canvas-zoom-out", () -> mainWindow.getCanvasArea().zoomOut());
        registerAction(applicationWindow, "canvas-fit-to-window", () -> mainWindow.getCanvasArea().fitCanvasToWindow());
        registerAction(applicationWindow, "canvas-fit-to-window-width", () -> mainWindow.getCanvasArea().fitCanvasToWindowWidth());
        registerAction(applicationWindow, "canvas-fit-to-window-height", () -> mainWindow.getCanvasArea().fitCanvasToWindowHeight());
        registerAction(applicationWindow, "canvas-zoom-set-16-to-1", () -> mainWindow.getCanvasArea().setZoom(16.0f));
        registerAction(applicationWindow, "canvas-zoom-set-8-to-1", () -> mainWindow.getCanvasArea().setZoom(8.0f));
        registerAction(applicationWindow, "canvas-zoom-set-4-to-1", () -> mainWindow.getCanvasArea().setZoom(4.0f));
        registerAction(applicationWindow, "canvas-zoom-set-2-to-1", () -> mainWindow.getCanvasArea().setZoom(2.0f));
        registerAction(applicationWindow, "canvas-zoom-set-1-to-1", () -> mainWindow.getCanvasArea().setZoom(1.0f));
        registerAction(applicationWindow, "canvas-zoom-set-1-to-2", () -> mainWindow.getCanvasArea().setZoom(0.5f));
        registerAction(applicationWindow, "canvas-zoom-set-1-to-4", () -> mainWindow.getCanvasArea().setZoom(0.25f));
        registerAction(applicationWindow, "canvas-zoom-set-1-to-8", () -> mainWindow.getCanvasArea().setZoom(0.125f));
        registerAction(applicationWindow, "canvas-zoom-set-1-to-16", () -> mainWindow.getCanvasArea().setZoom(0.0625f));

        //Rotation
        registerAction(applicationWindow, "canvas-rotation-reset", () -> mainWindow.getCanvasArea().resetRotation());
        registerAction(applicationWindow, "canvas-rotate-cw-15", () -> mainWindow.getCanvasArea().rotateBy(Math.toRadians(15f)));
        registerAction(applicationWindow, "canvas-rotate-ccw-15", () -> mainWindow.getCanvasArea().rotateBy(Math.toRadians(-15f)));
        registerAction(applicationWindow, "canvas-rotate-cw-90", () -> mainWindow.getCanvasArea().rotateBy(Math.toRadians(90f)));
        registerAction(applicationWindow, "canvas-rotate-ccw-90", () -> mainWindow.getCanvasArea().rotateBy(Math.toRadians(-90f)));
        registerAction(applicationWindow, "canvas-rotate-180", () -> mainWindow.getCanvasArea().rotateBy(Math.toRadians(180f)));
        registerAction(applicationWindow, "canvas-rotation-set-0", () -> mainWindow.getCanvasArea().setRotation(Math.toRadians(0f)));
        registerAction(applicationWindow, "canvas-rotation-set-90", () -> mainWindow.getCanvasArea().setRotation(Math.toRadians(90f)));
        registerAction(applicationWindow, "canvas-rotation-set-180", () -> mainWindow.getCanvasArea().setRotation(Math.toRadians(180f)));
        registerAction(applicationWindow, "canvas-rotation-set-270", () -> mainWindow.getCanvasArea().setRotation(Math.toRadians(270f)));

        //Flip
        registerAction(applicationWindow, "canvas-flip-reset", () -> resetFlip(mainWindow));

        canvasFlipHorizontal = SimpleAction.stateful("canvas-flip-horizontal", null, Variant.boolean_(false));
        canvasFlipHorizontal.onChangeState(value -> toggleFlipHorizontal(value, mainWindow));

        canvasFlipVertical = SimpleAction.stateful("canvas-flip-vertical", null, Variant.boolean_(false));
        canvasFlipVertical.onChangeState(value -> toggleFlipVertical(value, mainWindow));

        //Tiles
        canvasShowTiles = SimpleAction.stateful("canvas-show-tiles", null, Variant.boolean_(false));
        canvasShowTiles.onChangeState(value -> toggleShowTiles(value, mainWindow));

        registerAction(applicationWindow, "canvas-tiles-set-1x1", () -> setTileSteps(mainWindow, 0, 0));
        registerAction(applicationWindow, "canvas-tiles-set-3x3", () -> setTileSteps(mainWindow, 1, 1));
        registerAction(applicationWindow, "canvas-tiles-set-5x5", () -> setTileSteps(mainWindow, 2, 2));
        registerAction(applicationWindow, "canvas-tiles-set-7x7", () -> setTileSteps(mainWindow, 3, 3));
        registerAction(applicationWindow, "canvas-tiles-set-9x9", () -> setTileSteps(mainWindow, 4, 4));
        registerAction(applicationWindow, "canvas-tiles-set-3x1", () -> setTileSteps(mainWindow, 1, 0));
        registerAction(applicationWindow, "canvas-tiles-set-5x3", () -> setTileSteps(mainWindow, 2, 1));
        registerAction(applicationWindow, "canvas-tiles-set-7x3", () -> setTileSteps(mainWindow, 3, 1));
        registerAction(applicationWindow, "canvas-tiles-set-9x3", () -> setTileSteps(mainWindow, 4, 1));
        registerAction(applicationWindow, "canvas-tiles-set-1x3", () -> setTileSteps(mainWindow, 0, 1));
        registerAction(applicationWindow, "canvas-tiles-set-3x5", () -> setTileSteps(mainWindow, 1, 2));
        registerAction(applicationWindow, "canvas-tiles-set-3x7", () -> setTileSteps(mainWindow, 1, 3));
        registerAction(applicationWindow, "canvas-tiles-set-3x9", () -> setTileSteps(mainWindow, 1, 4));

        //Grid
        canvasShowGrid = SimpleAction.stateful("canvas-show-grid", null, Variant.boolean_(false));
        canvasShowGrid.onChangeState(value -> toggleShowGrid(value, mainWindow));

        canvasBoldGridLines = SimpleAction.stateful("canvas-grid-bold-lines", null, Variant.boolean_(false));
        canvasBoldGridLines.onChangeState(value -> toggleBoldGridLines(value, mainWindow));

        registerAction(applicationWindow, "canvas-grid-set-1x1", () -> setGridSteps(mainWindow, 1, 1));
        registerAction(applicationWindow, "canvas-grid-set-8x8", () -> setGridSteps(mainWindow, 8, 8));
        registerAction(applicationWindow, "canvas-grid-set-16x16", () -> setGridSteps(mainWindow, 16, 16));
        registerAction(applicationWindow, "canvas-grid-set-32x32", () -> setGridSteps(mainWindow, 32, 32));
        registerAction(applicationWindow, "canvas-grid-set-64x64", () -> setGridSteps(mainWindow, 64, 64));
        registerAction(applicationWindow, "canvas-grid-set-128x128", () -> setGridSteps(mainWindow, 128, 128));

        applicationWindow.addAction(fullscreenAction);
        applicationWindow.addAction(canvasFlipHorizontal);
        applicationWindow.addAction(canvasFlipVertical);
        applicationWindow.addAction(canvasShowTiles);
        applicationWindow.addAction(canvasShowGrid);
        applicationWindow.addAction(canvasBoldGridLines);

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

    private void registerAction(ApplicationWindow applicationWindow, String name, Runnable callback) {
        SimpleAction action = new SimpleAction(name, null);
        action.onActivate(parameter -> callback.run());
        applicationWindow.addAction(action);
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

    private void resetView(MainWindow mainWindow) {
        mainWindow.getCanvasArea().resetView();
        resetFlip(mainWindow);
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

    private void toggleShowTiles(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowTiles.setState(value);
            mainWindow.getCanvasArea().setShowTiles(state);
        }
    }

    private void setTileSteps(MainWindow mainWindow, int stepX, int stepY) {
        canvasShowTiles.setState(Variant.boolean_(true));
        mainWindow.getCanvasArea().setShowTiles(true);
        mainWindow.getCanvasArea().setTileSteps(stepX, stepY);
    }

    private void toggleShowGrid(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowGrid.setState(value);
            mainWindow.getCanvasArea().setShowGrid(state);
        }
    }

    private void toggleBoldGridLines(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasBoldGridLines.setState(value);
            mainWindow.getCanvasArea().setBoldGridLines(state);
        }
    }

    private void setGridSteps(MainWindow mainWindow, int stepX, int stepY) {
        canvasShowGrid.setState(Variant.boolean_(true));
        mainWindow.getCanvasArea().setShowGrid(true);
        mainWindow.getCanvasArea().setGridSteps(stepX, stepY);
    }
}
