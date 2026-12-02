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
        SimpleAction canvasResetView = new SimpleAction("canvas-reset-view", null);
        canvasResetView.onActivate(parameter -> resetView(mainWindow));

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

        //Tiles
        canvasShowTiles = SimpleAction.stateful("canvas-show-tiles", null, Variant.boolean_(false));
        canvasShowTiles.onChangeState(value -> toggleShowTiles(value, mainWindow));

        SimpleAction canvasTilesSet1x1 = new SimpleAction("canvas-tiles-set-1x1", null);
        canvasTilesSet1x1.onActivate(parameter -> setTileSteps(mainWindow, 0, 0));

        SimpleAction canvasTilesSet3x3 = new SimpleAction("canvas-tiles-set-3x3", null);
        canvasTilesSet3x3.onActivate(parameter -> setTileSteps(mainWindow, 1, 1));

        SimpleAction canvasTilesSet5x5 = new SimpleAction("canvas-tiles-set-5x5", null);
        canvasTilesSet5x5.onActivate(parameter -> setTileSteps(mainWindow, 2, 2));

        SimpleAction canvasTilesSet7x7 = new SimpleAction("canvas-tiles-set-7x7", null);
        canvasTilesSet7x7.onActivate(parameter -> setTileSteps(mainWindow, 3, 3));

        SimpleAction canvasTilesSet9x9 = new SimpleAction("canvas-tiles-set-9x9", null);
        canvasTilesSet9x9.onActivate(parameter -> setTileSteps(mainWindow, 4, 4));

        SimpleAction canvasTilesSet3x1 = new SimpleAction("canvas-tiles-set-3x1", null);
        canvasTilesSet3x1.onActivate(parameter -> setTileSteps(mainWindow, 1, 0));

        SimpleAction canvasTilesSet5x3 = new SimpleAction("canvas-tiles-set-5x3", null);
        canvasTilesSet5x3.onActivate(parameter -> setTileSteps(mainWindow, 2, 1));

        SimpleAction canvasTilesSet7x3 = new SimpleAction("canvas-tiles-set-7x3", null);
        canvasTilesSet7x3.onActivate(parameter -> setTileSteps(mainWindow, 3, 1));

        SimpleAction canvasTilesSet9x3 = new SimpleAction("canvas-tiles-set-9x3", null);
        canvasTilesSet9x3.onActivate(parameter -> setTileSteps(mainWindow, 4, 1));

        SimpleAction canvasTilesSet1x3 = new SimpleAction("canvas-tiles-set-1x3", null);
        canvasTilesSet1x3.onActivate(parameter -> setTileSteps(mainWindow, 0, 1));

        SimpleAction canvasTilesSet3x5 = new SimpleAction("canvas-tiles-set-3x5", null);
        canvasTilesSet3x5.onActivate(parameter -> setTileSteps(mainWindow, 1, 2));

        SimpleAction canvasTilesSet3x7 = new SimpleAction("canvas-tiles-set-3x7", null);
        canvasTilesSet3x7.onActivate(parameter -> setTileSteps(mainWindow, 1, 3));

        SimpleAction canvasTilesSet3x9 = new SimpleAction("canvas-tiles-set-3x9", null);
        canvasTilesSet3x9.onActivate(parameter -> setTileSteps(mainWindow, 1, 4));

        //Grid
        canvasShowGrid = SimpleAction.stateful("canvas-show-grid", null, Variant.boolean_(false));
        canvasShowGrid.onChangeState(value -> toggleShowGrid(value, mainWindow));

        canvasBoldGridLines = SimpleAction.stateful("canvas-grid-bold-lines", null, Variant.boolean_(false));
        canvasBoldGridLines.onChangeState(value -> toggleBoldGridLines(value, mainWindow));

        SimpleAction canvasGridSet1x1 = new SimpleAction("canvas-grid-set-1x1", null);
        canvasGridSet1x1.onActivate(parameter -> setGridSteps(mainWindow, 1, 1));

        SimpleAction canvasGridSet8x8 = new SimpleAction("canvas-grid-set-8x8", null);
        canvasGridSet8x8.onActivate(parameter -> setGridSteps(mainWindow, 8, 8));

        SimpleAction canvasGridSet16x16 = new SimpleAction("canvas-grid-set-16x16", null);
        canvasGridSet16x16.onActivate(parameter -> setGridSteps(mainWindow, 16, 16));

        SimpleAction canvasGridSet32x32 = new SimpleAction("canvas-grid-set-32x32", null);
        canvasGridSet32x32.onActivate(parameter -> setGridSteps(mainWindow, 32, 32));

        SimpleAction canvasGridSet64x64 = new SimpleAction("canvas-grid-set-64x64", null);
        canvasGridSet64x64.onActivate(parameter -> setGridSteps(mainWindow, 64, 64));

        SimpleAction canvasGridSet128x128 = new SimpleAction("canvas-grid-set-128x128", null);
        canvasGridSet128x128.onActivate(parameter -> setGridSteps(mainWindow, 128, 128));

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
        applicationWindow.addAction(canvasShowTiles);
        applicationWindow.addAction(canvasTilesSet1x1);
        applicationWindow.addAction(canvasTilesSet3x3);
        applicationWindow.addAction(canvasTilesSet5x5);
        applicationWindow.addAction(canvasTilesSet7x7);
        applicationWindow.addAction(canvasTilesSet9x9);
        applicationWindow.addAction(canvasTilesSet3x1);
        applicationWindow.addAction(canvasTilesSet5x3);
        applicationWindow.addAction(canvasTilesSet7x3);
        applicationWindow.addAction(canvasTilesSet9x3);
        applicationWindow.addAction(canvasTilesSet1x3);
        applicationWindow.addAction(canvasTilesSet3x5);
        applicationWindow.addAction(canvasTilesSet3x7);
        applicationWindow.addAction(canvasTilesSet3x9);
        applicationWindow.addAction(canvasShowGrid);
        applicationWindow.addAction(canvasBoldGridLines);
        applicationWindow.addAction(canvasGridSet1x1);
        applicationWindow.addAction(canvasGridSet8x8);
        applicationWindow.addAction(canvasGridSet16x16);
        applicationWindow.addAction(canvasGridSet32x32);
        applicationWindow.addAction(canvasGridSet64x64);
        applicationWindow.addAction(canvasGridSet128x128);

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
