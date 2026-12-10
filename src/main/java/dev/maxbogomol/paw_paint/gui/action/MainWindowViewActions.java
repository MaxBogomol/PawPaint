package dev.maxbogomol.paw_paint.gui.action;

import dev.maxbogomol.paw_paint.PawPaint;
import dev.maxbogomol.paw_paint.gui.language.Languages;
import dev.maxbogomol.paw_paint.gui.settings.AppearanceSettings;
import dev.maxbogomol.paw_paint.gui.settings.CanvasSettings;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import dev.maxbogomol.paw_paint.gui.window.dialog.canvas.*;
import org.gnome.gio.SimpleAction;
import org.gnome.glib.Variant;
import org.gnome.gtk.Application;
import org.gnome.gtk.ApplicationWindow;
import org.javagi.glib.types.VariantTypes;

public class MainWindowViewActions {
    private final MainWindow mainWindow;

    private SimpleAction fullscreenAction;
    private SimpleAction transparentWindowAction;

    private SimpleAction windowMenuPositionAction;
    private SimpleAction windowMenuLayoutAction;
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

    public MainWindowViewActions(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
    }

    public void init() {
        ApplicationWindow applicationWindow = mainWindow.getApplicationWindow();

        //Window
        fullscreenAction = SimpleAction.stateful("window-fullscreen", null, Variant.boolean_(false));
        fullscreenAction.onChangeState(this::toggleFullscreen);

        transparentWindowAction = SimpleAction.stateful("window-transparent", null, Variant.boolean_(false));
        transparentWindowAction.onChangeState(this::toggleTransparentWindow);

        //Menu
        windowMenuPositionAction = SimpleAction.stateful("window-menu-position", VariantTypes.STRING, Variant.string("header"));
        windowMenuPositionAction.onChangeState(this::setWindowMenuPosition);

        windowMenuLayoutAction = SimpleAction.stateful("window-menu-layout", VariantTypes.STRING, Variant.string("expanded"));
        windowMenuLayoutAction.onChangeState(this::setWindowMenuLayout);

        windowMenuStyleAction = SimpleAction.stateful("window-menu-style", VariantTypes.STRING, Variant.string("icons"));
        windowMenuStyleAction.onChangeState(this::setWindowMenuStyle);

        //Canvas
        registerAction(applicationWindow, "canvas-view-reset", this::resetView);

        canvasShowAllAction = SimpleAction.stateful("canvas-show-all", null, Variant.boolean_(false));
        canvasShowAllAction.onChangeState(this::toggleShowAll);

        //Position
        registerAction(applicationWindow, "canvas-position-reset", () -> mainWindow.getCanvasArea().resetPosition());
        registerAction(applicationWindow, "canvas-position-set", () -> new ChangePositionDialogWindow(mainWindow));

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
        registerAction(applicationWindow, "canvas-zoom-set", () -> new ChangeZoomDialogWindow(mainWindow));
        registerAction(applicationWindow, "canvas-zoom-set-ratio", () -> new ChangeZoomRatioDialogWindow(mainWindow));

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
        registerAction(applicationWindow, "canvas-rotation-set", () -> new ChangeRotationDialogWindow(mainWindow));

        canvasTouchRotationSnapAction = SimpleAction.stateful("canvas-touch-rotation-snap", null, Variant.boolean_(true));
        canvasTouchRotationSnapAction.onChangeState(this::toggleTouchRotationSnap);
        applicationWindow.addAction(canvasTouchRotationSnapAction);

        //Flip
        registerAction(applicationWindow, "canvas-flip-reset", this::resetFlip);

        canvasFlipHorizontalAction = SimpleAction.stateful("canvas-flip-horizontal", null, Variant.boolean_(false));
        canvasFlipHorizontalAction.onChangeState(this::toggleFlipHorizontal);

        canvasFlipVerticalAction = SimpleAction.stateful("canvas-flip-vertical", null, Variant.boolean_(false));
        canvasFlipVerticalAction.onChangeState(this::toggleFlipVertical);

        //Tiles
        canvasShowTilesAction = SimpleAction.stateful("canvas-show-tiles", null, Variant.boolean_(false));
        canvasShowTilesAction.onChangeState(this::toggleShowTiles);

        registerAction(applicationWindow, "canvas-tiles-set-1x1", () -> setTileSteps(0, 0));
        registerAction(applicationWindow, "canvas-tiles-set-3x3", () -> setTileSteps(1, 1));
        registerAction(applicationWindow, "canvas-tiles-set-5x5", () -> setTileSteps(2, 2));
        registerAction(applicationWindow, "canvas-tiles-set-7x7", () -> setTileSteps(3, 3));
        registerAction(applicationWindow, "canvas-tiles-set-9x9", () -> setTileSteps(4, 4));
        registerAction(applicationWindow, "canvas-tiles-set-3x1", () -> setTileSteps(1, 0));
        registerAction(applicationWindow, "canvas-tiles-set-5x3", () -> setTileSteps(2, 1));
        registerAction(applicationWindow, "canvas-tiles-set-7x3", () -> setTileSteps(3, 1));
        registerAction(applicationWindow, "canvas-tiles-set-9x3", () -> setTileSteps(4, 1));
        registerAction(applicationWindow, "canvas-tiles-set-1x3", () -> setTileSteps(0, 1));
        registerAction(applicationWindow, "canvas-tiles-set-3x5", () -> setTileSteps(1, 2));
        registerAction(applicationWindow, "canvas-tiles-set-3x7", () -> setTileSteps(1, 3));
        registerAction(applicationWindow, "canvas-tiles-set-3x9", () -> setTileSteps(1, 4));
        registerAction(applicationWindow, "canvas-tiles-set", () -> new ChangeTilesDialogWindow(mainWindow));

        //Grid
        canvasShowGridAction = SimpleAction.stateful("canvas-show-grid", null, Variant.boolean_(false));
        canvasShowGridAction.onChangeState(this::toggleShowGrid);

        canvasBoldGridLinesAction = SimpleAction.stateful("canvas-grid-bold-lines", null, Variant.boolean_(false));
        canvasBoldGridLinesAction.onChangeState(this::toggleBoldGridLines);

        registerAction(applicationWindow, "canvas-grid-set-1x1", () -> setGridSteps(1, 1));
        registerAction(applicationWindow, "canvas-grid-set-8x8", () -> setGridSteps(8, 8));
        registerAction(applicationWindow, "canvas-grid-set-16x16", () -> setGridSteps(16, 16));
        registerAction(applicationWindow, "canvas-grid-set-32x32", () -> setGridSteps(32, 32));
        registerAction(applicationWindow, "canvas-grid-set-64x64", () -> setGridSteps(64, 64));
        registerAction(applicationWindow, "canvas-grid-set-128x128", () -> setGridSteps(128, 128));
        registerAction(applicationWindow, "canvas-grid-set", () -> new ChangeGridDialogWindow(mainWindow));

        //Anchor Points
        canvasShowAnchorPointsAction = SimpleAction.stateful("canvas-show-anchor-points", null, Variant.boolean_(true));
        canvasShowAnchorPointsAction.onChangeState(this::toggleShowAnchorPoints);

        canvasShowDragMovingAnchorPointsAction = SimpleAction.stateful("canvas-anchor-points-drag-moving", null, Variant.boolean_(true));
        canvasShowDragMovingAnchorPointsAction.onChangeState(this::toggleShowDragMovingAnchorPoints);

        canvasShowDragRotatingAnchorPointsAction = SimpleAction.stateful("canvas-anchor-points-drag-rotating", null, Variant.boolean_(true));
        canvasShowDragRotatingAnchorPointsAction.onChangeState(this::toggleShowDragRotatingAnchorPoints);

        canvasShowTouchAnchorPointsAction = SimpleAction.stateful("canvas-anchor-points-touch", null, Variant.boolean_(true));
        canvasShowTouchAnchorPointsAction.onChangeState(this::toggleShowTouchAnchorPoints);

        applicationWindow.addAction(fullscreenAction);
        applicationWindow.addAction(transparentWindowAction);
        applicationWindow.addAction(windowMenuPositionAction);
        applicationWindow.addAction(windowMenuLayoutAction);
        applicationWindow.addAction(windowMenuStyleAction);
        applicationWindow.addAction(canvasShowAllAction);
        applicationWindow.addAction(canvasTouchRotationSnapAction);
        applicationWindow.addAction(canvasFlipHorizontalAction);
        applicationWindow.addAction(canvasFlipVerticalAction);
        applicationWindow.addAction(canvasShowTilesAction);
        applicationWindow.addAction(canvasShowGridAction);
        applicationWindow.addAction(canvasBoldGridLinesAction);
        applicationWindow.addAction(canvasShowAnchorPointsAction);
        applicationWindow.addAction(canvasShowDragMovingAnchorPointsAction);
        applicationWindow.addAction(canvasShowDragRotatingAnchorPointsAction);
        applicationWindow.addAction(canvasShowTouchAnchorPointsAction);
    }

    public void initNotifications() {
        ApplicationWindow applicationWindow = mainWindow.getApplicationWindow();

        PawPaint pawPaint = PawPaint.getInstance();
        AppearanceSettings appearanceSettings = pawPaint.getAppSettings().appearance;

        applicationWindow.onNotify("fullscreened", _ -> {
            boolean isFullscreen = applicationWindow.isFullscreen();
            Variant state = fullscreenAction.getState();
            if (state != null && state.getBoolean() != isFullscreen) {
                fullscreenAction.setState(Variant.boolean_(isFullscreen));
            }

            windowMenuPositionAction.setEnabled(!isFullscreen);

            if (!isFullscreen) {
                setWindowMenuPosition(windowMenuPositionAction.getState());
            } else {
                if (appearanceSettings.moveMenuToWindowInFullscreen) mainWindow.setMenuWindowMode();
            }
        });
    }

    public void initAccelerators() {
        PawPaint pawPaint = PawPaint.getInstance();
        Application application = pawPaint.getApplication();

        application.setAccelsForAction("win.window-fullscreen", new String[]{"F11"});
    }

    public void initDefault() {
        PawPaint pawPaint = PawPaint.getInstance();
        AppearanceSettings appearanceSettings = pawPaint.getAppSettings().appearance;
        CanvasSettings canvasSettings = pawPaint.getAppSettings().canvas;

        //Appearance
        setWindowMenuPosition(Variant.string(appearanceSettings.menuPosition.getName()));
        setWindowMenuLayout(Variant.string(appearanceSettings.menuLayout.getName()));
        setWindowMenuStyle(Variant.string(appearanceSettings.menuStyle.getName()));

        //Canvas
        toggleShowAnchorPoints(Variant.boolean_(canvasSettings.showAnchorPoints));
        toggleShowDragMovingAnchorPoints(Variant.boolean_(canvasSettings.showDragMovingAnchorPoints));
        toggleShowDragRotatingAnchorPoints(Variant.boolean_(canvasSettings.showDragRotatingAnchorPoints));
        toggleShowTouchAnchorPoints(Variant.boolean_(canvasSettings.showTouchAnchorPoints));

        toggleTouchRotationSnap(Variant.boolean_(canvasSettings.touchRotationSnap));
    }

    private void registerAction(ApplicationWindow applicationWindow, String name, Runnable callback) {
        SimpleAction action = new SimpleAction(name, null);
        action.onActivate(parameter -> callback.run());
        applicationWindow.addAction(action);
    }

    private void toggleFullscreen(Variant value) {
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

    private void toggleTransparentWindow(Variant value) {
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

    private void setWindowMenuPosition(Variant value) {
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

    private void setWindowMenuLayout(Variant value) {
        if (value != null) {
            String state = value.getString(null);
            windowMenuLayoutAction.setState(Variant.string(state));

            switch (state) {
                case "expanded": {
                    mainWindow.getMenu().setExpandedButtonMode();
                    break;
                }
                case "compact": {
                    mainWindow.getMenu().setCompactButtonMode();
                    break;
                }
            }
        }
    }

    private void setWindowMenuStyle(Variant value) {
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

    private void toggleShowAll(Variant value) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowAllAction.setState(value);
            mainWindow.getCanvasArea().setShowAll(state);
        }
    }

    private void resetView() {
        mainWindow.getCanvasArea().resetView();
        resetFlip();
        toggleShowTiles(Variant.boolean_(false));
    }

    private void toggleTouchRotationSnap(Variant value) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasTouchRotationSnapAction.setState(value);
            mainWindow.getCanvasArea().setTouchRotationSnap(state);
        }
    }

    private void resetFlip() {
        canvasFlipHorizontalAction.setState(Variant.boolean_(false));
        canvasFlipVerticalAction.setState(Variant.boolean_(false));
        mainWindow.getCanvasArea().resetFlip();
    }

    private void toggleFlipHorizontal(Variant value) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasFlipHorizontalAction.setState(value);
            mainWindow.getCanvasArea().setFlipHorizontal(state);
        }
    }

    private void toggleFlipVertical(Variant value) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasFlipVerticalAction.setState(value);
            mainWindow.getCanvasArea().setFlipVertical(state);
        }
    }

    private void toggleShowTiles(Variant value) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowTilesAction.setState(value);
            mainWindow.getCanvasArea().setShowTiles(state);
        }
    }

    private void setTileSteps(int stepX, int stepY) {
        canvasShowTilesAction.setState(Variant.boolean_(true));
        mainWindow.getCanvasArea().setShowTiles(true);
        mainWindow.getCanvasArea().setTileSteps(stepX, stepY);
    }

    private void toggleShowGrid(Variant value) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowGridAction.setState(value);
            mainWindow.getCanvasArea().setShowGrid(state);
        }
    }

    private void toggleBoldGridLines(Variant value) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasBoldGridLinesAction.setState(value);
            mainWindow.getCanvasArea().setBoldGridLines(state);
        }
    }

    private void setGridSteps(int stepX, int stepY) {
        canvasShowGridAction.setState(Variant.boolean_(true));
        mainWindow.getCanvasArea().setShowGrid(true);
        mainWindow.getCanvasArea().setGridSteps(stepX, stepY);
    }

    private void toggleShowAnchorPoints(Variant value) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowAnchorPointsAction.setState(value);
            mainWindow.getCanvasArea().setShowAnchorPoints(state);
        }
    }

    private void enableShowAnchorPoints() {
        Variant value = canvasShowAnchorPointsAction.getState();
        if (value != null && !value.getBoolean()) {
            toggleShowAnchorPoints(Variant.boolean_(true));
        }
    }

    private void toggleShowDragMovingAnchorPoints(Variant value) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowDragMovingAnchorPointsAction.setState(value);
            mainWindow.getCanvasArea().setShowDragMovingAnchorPoints(state);
            if (state) enableShowAnchorPoints();
        }
    }

    private void toggleShowDragRotatingAnchorPoints(Variant value) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowDragRotatingAnchorPointsAction.setState(value);
            mainWindow.getCanvasArea().setShowDragRotatingAnchorPoints(state);
            if (state) enableShowAnchorPoints();
        }
    }

    private void toggleShowTouchAnchorPoints(Variant value) {
        if (value != null) {
            boolean state = value.getBoolean();
            canvasShowTouchAnchorPointsAction.setState(value);
            mainWindow.getCanvasArea().setShowTouchAnchorPoints(state);
            if (state) enableShowAnchorPoints();
        }
    }

    public boolean isWindowMenuText() {
        Variant state = windowMenuStyleAction.getState();
        if (state != null) return state.getBoolean();
        return false;
    }
}
