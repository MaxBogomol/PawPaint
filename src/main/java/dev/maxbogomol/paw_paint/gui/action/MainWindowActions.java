package dev.maxbogomol.paw_paint.gui.action;

import dev.maxbogomol.paw_paint.PawPaint;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import org.gnome.gio.SimpleAction;
import org.gnome.glib.Variant;
import org.gnome.gtk.Application;
import org.gnome.gtk.ApplicationWindow;
import org.javagi.glib.types.VariantTypes;

public class MainWindowActions {

    private SimpleAction fullscreenAction;
    private SimpleAction transparentWindowAction;

    private SimpleAction windowMenuPositionAction;
    private SimpleAction windowMenuStyleAction;

    private SimpleAction canvasShowAllAction;

    private SimpleAction canvasTouchRotationSnapAction;

    private SimpleAction canvasFlipHorizontalAction;
    private SimpleAction canvasFlipVerticalAction;

    private SimpleAction canvasShowTilesAction;

    private SimpleAction canvasShowGridAction;
    private SimpleAction canvasBoldGridLinesAction;

    private SimpleAction canvasShowAnchorPointsAction;
    private SimpleAction canvasShowDragMovingAnchorPointsAction;
    private SimpleAction canvasShowDragRotatingAnchorPointsAction;
    private SimpleAction canvasShowTouchAnchorPointsAction;

    public void create(MainWindow mainWindow) {
        PawPaint pawPaint = PawPaint.getInstance();
        Application application = pawPaint.getApplication();
        ApplicationWindow applicationWindow = mainWindow.getApplicationWindow();

        //Window
        fullscreenAction = SimpleAction.stateful("toggle-fullscreen", null, Variant.boolean_(false));
        fullscreenAction.onChangeState(value -> toggleFullscreen(value, mainWindow));

        transparentWindowAction = SimpleAction.stateful("window-transparent", null, Variant.boolean_(false));
        transparentWindowAction.onChangeState(value -> toggleTransparentWindow(value, mainWindow));

        //Menu
        windowMenuPositionAction = SimpleAction.stateful("window-menu-position", VariantTypes.STRING, Variant.string("header"));
        windowMenuPositionAction.onChangeState(value -> setWindowMenuPosition(value, mainWindow));

        windowMenuStyleAction = SimpleAction.stateful("window-menu-style", VariantTypes.STRING, Variant.string("icons"));
        windowMenuStyleAction.onChangeState(value -> setWindowMenuStyle(value, mainWindow));

        //Canvas
        registerAction(applicationWindow, "canvas-reset-view", () -> resetView(mainWindow));

        canvasShowAllAction = SimpleAction.stateful("canvas-show-all", null, Variant.boolean_(false));
        canvasShowAllAction.onChangeState(value -> toggleShowAll(value, mainWindow));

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

        canvasTouchRotationSnapAction = SimpleAction.stateful("canvas-touch-rotation-snap", null, Variant.boolean_(true));
        canvasTouchRotationSnapAction.onChangeState(value -> toggleTouchRotationSnap(value, mainWindow));
        applicationWindow.addAction(canvasTouchRotationSnapAction);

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

        canvasFlipHorizontalAction = SimpleAction.stateful("canvas-flip-horizontal", null, Variant.boolean_(false));
        canvasFlipHorizontalAction.onChangeState(value -> toggleFlipHorizontal(value, mainWindow));

        canvasFlipVerticalAction = SimpleAction.stateful("canvas-flip-vertical", null, Variant.boolean_(false));
        canvasFlipVerticalAction.onChangeState(value -> toggleFlipVertical(value, mainWindow));

        //Tiles
        canvasShowTilesAction = SimpleAction.stateful("canvas-show-tiles", null, Variant.boolean_(false));
        canvasShowTilesAction.onChangeState(value -> toggleShowTiles(value, mainWindow));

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
        canvasShowGridAction = SimpleAction.stateful("canvas-show-grid", null, Variant.boolean_(false));
        canvasShowGridAction.onChangeState(value -> toggleShowGrid(value, mainWindow));

        canvasBoldGridLinesAction = SimpleAction.stateful("canvas-grid-bold-lines", null, Variant.boolean_(false));
        canvasBoldGridLinesAction.onChangeState(value -> toggleBoldGridLines(value, mainWindow));

        registerAction(applicationWindow, "canvas-grid-set-1x1", () -> setGridSteps(mainWindow, 1, 1));
        registerAction(applicationWindow, "canvas-grid-set-8x8", () -> setGridSteps(mainWindow, 8, 8));
        registerAction(applicationWindow, "canvas-grid-set-16x16", () -> setGridSteps(mainWindow, 16, 16));
        registerAction(applicationWindow, "canvas-grid-set-32x32", () -> setGridSteps(mainWindow, 32, 32));
        registerAction(applicationWindow, "canvas-grid-set-64x64", () -> setGridSteps(mainWindow, 64, 64));
        registerAction(applicationWindow, "canvas-grid-set-128x128", () -> setGridSteps(mainWindow, 128, 128));

        //Anchor Points
        canvasShowAnchorPointsAction = SimpleAction.stateful("canvas-show-anchor-points", null, Variant.boolean_(true));
        canvasShowAnchorPointsAction.onChangeState(value -> toggleShowAnchorPoints(value, mainWindow));

        canvasShowDragMovingAnchorPointsAction = SimpleAction.stateful("canvas-anchor-points-drag-moving", null, Variant.boolean_(true));
        canvasShowDragMovingAnchorPointsAction.onChangeState(value -> toggleShowDragMovingAnchorPoints(value, mainWindow));

        canvasShowDragRotatingAnchorPointsAction = SimpleAction.stateful("canvas-anchor-points-drag-rotating", null, Variant.boolean_(true));
        canvasShowDragRotatingAnchorPointsAction.onChangeState(value -> toggleShowDragRotatingAnchorPoints(value, mainWindow));

        canvasShowTouchAnchorPointsAction = SimpleAction.stateful("canvas-anchor-points-touch", null, Variant.boolean_(true));
        canvasShowTouchAnchorPointsAction.onChangeState(value -> toggleShowTouchAnchorPoints(value, mainWindow));

        applicationWindow.addAction(fullscreenAction);
        applicationWindow.addAction(transparentWindowAction);
        applicationWindow.addAction(windowMenuPositionAction);
        applicationWindow.addAction(windowMenuStyleAction);
        applicationWindow.addAction(canvasShowAllAction);
        applicationWindow.addAction(canvasFlipHorizontalAction);
        applicationWindow.addAction(canvasFlipVerticalAction);
        applicationWindow.addAction(canvasShowTilesAction);
        applicationWindow.addAction(canvasShowGridAction);
        applicationWindow.addAction(canvasBoldGridLinesAction);
        applicationWindow.addAction(canvasShowAnchorPointsAction);
        applicationWindow.addAction(canvasShowDragMovingAnchorPointsAction);
        applicationWindow.addAction(canvasShowDragRotatingAnchorPointsAction);
        applicationWindow.addAction(canvasShowTouchAnchorPointsAction);

        applicationWindow.onNotify("fullscreened", _ -> {
            boolean isFullscreen = applicationWindow.isFullscreen();
            Variant state = fullscreenAction.getState();
            if (state != null && state.getBoolean() != isFullscreen) {
                fullscreenAction.setState(Variant.boolean_(isFullscreen));
            }

            windowMenuPositionAction.setEnabled(!isFullscreen);

            if (!isFullscreen) {
                setWindowMenuPosition(windowMenuPositionAction.getState(), mainWindow);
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

    private void toggleFullscreen(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean isFullscreen = value.getBoolean();
            fullscreenAction.setState(value);

            if (isFullscreen) {
                mainWindow.getApplicationWindow().fullscreen();
            } else {
                mainWindow.getApplicationWindow().unfullscreen();
            }
        }
    }

    private void toggleTransparentWindow(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean isTransparent = value.getBoolean();
            transparentWindowAction.setState(value);

            if (isTransparent) {
                mainWindow.getApplicationWindow().addCssClass("pawpaint-transparent-window");
                mainWindow.getCanvasArea().setShowBackground(false);
            } else {
                mainWindow.getApplicationWindow().removeCssClass("pawpaint-transparent-window");
                mainWindow.getCanvasArea().setShowBackground(true);
            }
        }
    }

    private void setWindowMenuPosition(Variant value, MainWindow mainWindow) {
        if (value != null) {
            String state = value.getString(null);
            windowMenuPositionAction.setState(Variant.string(state));

            switch (state) {
                case "header": {
                    mainWindow.setMenuHeaderMode();
                    break;
                }
                case "window": {
                    mainWindow.setMenuWindowMode();
                    break;
                }
            }
        }
    }

    private void setWindowMenuStyle(Variant value, MainWindow mainWindow) {
        if (value != null) {
            String state = value.getString(null);
            windowMenuStyleAction.setState(Variant.string(state));

            switch (state) {
                case "text": {
                    mainWindow.getMenu().setTextMode();
                    break;
                }
                case "icons": {
                    mainWindow.getMenu().setIconMode();
                    break;
                }
            }
        }
    }

    private void toggleShowAll(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowAllAction.setState(value);
            mainWindow.getCanvasArea().setShowAll(state);
        }
    }

    private void resetView(MainWindow mainWindow) {
        mainWindow.getCanvasArea().resetView();
        resetFlip(mainWindow);
    }

    private void toggleTouchRotationSnap(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasTouchRotationSnapAction.setState(value);
            mainWindow.getCanvasArea().setTouchRotationSnap(state);
        }
    }

    private void resetFlip(MainWindow mainWindow) {
        canvasFlipHorizontalAction.setState(Variant.boolean_(false));
        canvasFlipVerticalAction.setState(Variant.boolean_(false));
        mainWindow.getCanvasArea().resetFlip();
    }

    private void toggleFlipHorizontal(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasFlipHorizontalAction.setState(value);
            mainWindow.getCanvasArea().setFlipHorizontal(state);
        }
    }

    private void toggleFlipVertical(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasFlipVerticalAction.setState(value);
            mainWindow.getCanvasArea().setFlipVertical(state);
        }
    }

    private void toggleShowTiles(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowTilesAction.setState(value);
            mainWindow.getCanvasArea().setShowTiles(state);
        }
    }

    private void setTileSteps(MainWindow mainWindow, int stepX, int stepY) {
        canvasShowTilesAction.setState(Variant.boolean_(true));
        mainWindow.getCanvasArea().setShowTiles(true);
        mainWindow.getCanvasArea().setTileSteps(stepX, stepY);
    }

    private void toggleShowGrid(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowGridAction.setState(value);
            mainWindow.getCanvasArea().setShowGrid(state);
        }
    }

    private void toggleBoldGridLines(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasBoldGridLinesAction.setState(value);
            mainWindow.getCanvasArea().setBoldGridLines(state);
        }
    }

    private void setGridSteps(MainWindow mainWindow, int stepX, int stepY) {
        canvasShowGridAction.setState(Variant.boolean_(true));
        mainWindow.getCanvasArea().setShowGrid(true);
        mainWindow.getCanvasArea().setGridSteps(stepX, stepY);
    }

    private void toggleShowAnchorPoints(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowAnchorPointsAction.setState(value);
            mainWindow.getCanvasArea().setShowAnchorPoints(state);
        }
    }

    private void enableShowAnchorPoints(MainWindow mainWindow) {
        Variant value = canvasShowAnchorPointsAction.getState();
        if (value != null && !value.getBoolean()) {
            toggleShowAnchorPoints(Variant.boolean_(true), mainWindow);
        }
    }

    private void toggleShowDragMovingAnchorPoints(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowDragMovingAnchorPointsAction.setState(value);
            mainWindow.getCanvasArea().setShowDragMovingAnchorPoints(state);
            if (state) enableShowAnchorPoints(mainWindow);
        }
    }

    private void toggleShowDragRotatingAnchorPoints(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowDragRotatingAnchorPointsAction.setState(value);
            mainWindow.getCanvasArea().setShowDragRotatingAnchorPoints(state);
            if (state) enableShowAnchorPoints(mainWindow);
        }
    }

    private void toggleShowTouchAnchorPoints(Variant value, MainWindow mainWindow) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowTouchAnchorPointsAction.setState(value);
            mainWindow.getCanvasArea().setShowTouchAnchorPoints(state);
            if (state) enableShowAnchorPoints(mainWindow);
        }
    }
}
