package dev.maxbogomol.paw_paint.gui.menu;

import org.gnome.gio.Menu;
import org.gnome.gtk.*;

public class MainWindowMenu {
    private final Box headerBarBox;
    private final Box windowBarBox;
    private final Box barBox;
    private final ScrolledWindow scrolledTabsBar;

    private final MenuButton fileButton;
    private final MenuButton editButton;
    private final MenuButton viewButton;
    private final MenuButton windowButton;
    private final MenuButton helpButton;

    public MainWindowMenu() {
        headerBarBox = new Box(Orientation.HORIZONTAL, 0);

        windowBarBox = new Box(Orientation.HORIZONTAL, 0);
        windowBarBox.addCssClass("toolbar");

        barBox = new Box(Orientation.HORIZONTAL, 0);
        barBox.addCssClass("linked");

        scrolledTabsBar = new ScrolledWindow();
        scrolledTabsBar.setPolicy(PolicyType.AUTOMATIC, PolicyType.NEVER);
        scrolledTabsBar.setHexpand(true);

        fileButton = createTabButton();
        editButton = createTabButton();
        viewButton = createTabButton();
        windowButton = createTabButton();
        helpButton = createTabButton();

        barBox.append(fileButton);
        barBox.append(editButton);
        barBox.append(viewButton);
        barBox.append(windowButton);
        barBox.append(helpButton);

        scrolledTabsBar.setChild(barBox);

        setIconMode();

        createViewMenu();
    }

    private MenuButton createTabButton() {
        MenuButton button = new MenuButton();
        button.setHalign(Align.CENTER);
        button.setValign(Align.CENTER);
        return button;
    }

    private void createViewMenu() {
        PopoverMenu popoverMenu = new PopoverMenu();
        popoverMenu.setFlags(PopoverMenuFlags.NESTED);

        Menu mainMenu = new Menu();

        //Window
        Menu windowMainMenu = new Menu();
        windowMainMenu.append("Fullscreen", "win.toggle-fullscreen");
        windowMainMenu.append("Transparent", "win.window-transparent");

        //Menu bar
        Menu menuBarMenu = new Menu();

        Menu menuBarPositionMenu = new Menu();
        menuBarPositionMenu.append("Header", "win.window-menu-position::header");
        menuBarPositionMenu.append("Window", "win.window-menu-position::window");
        menuBarMenu.appendSection("Position", menuBarPositionMenu);
        Menu menuBarStyleMenu = new Menu();
        menuBarStyleMenu.append("Text", "win.window-menu-style::text");
        menuBarStyleMenu.append("Icons", "win.window-menu-style::icons");
        menuBarMenu.appendSection("Style", menuBarStyleMenu);

        windowMainMenu.appendSubmenu("Menu Bar", menuBarMenu);

        mainMenu.appendSection("Window", windowMainMenu);

        //Canvas
        Menu canvasMainMenu = new Menu();

        //View
        Menu viewMenu = new Menu();
        viewMenu.append("Reset View", "win.canvas-reset-view");
        Menu viewCanvasMenu = new Menu();
        viewCanvasMenu.append("Show All", "win.canvas-show-all");
        viewMenu.appendSection(null, viewCanvasMenu);

        //Position
        Menu positionMenu = new Menu();
        positionMenu.append("Reset Position", "win.canvas-reset-position");

        //Zoom
        Menu zoomMenu = new Menu();
        zoomMenu.append("Reset Zoom", "win.canvas-zoom-reset");
        Menu zoomFreeMenu = new Menu();
        zoomFreeMenu.append("Zoom In", "win.canvas-zoom-in");
        zoomFreeMenu.append("Zoom Out", "win.canvas-zoom-out");
        zoomMenu.appendSection(null, zoomFreeMenu);
        Menu zoomFitMenu = new Menu();
        zoomFitMenu.append("Fit to Window", "win.canvas-fit-to-window");
        zoomFitMenu.append("Fit to Window Width", "win.canvas-fit-to-window-width");
        zoomFitMenu.append("Fit to Window Height", "win.canvas-fit-to-window-height");
        zoomMenu.appendSection(null, zoomFitMenu);
        Menu zoomFixedMenu = new Menu();
        zoomFixedMenu.append("16:1 (1600%)", "win.canvas-zoom-set-16-to-1");
        zoomFixedMenu.append("8:1 (800%)", "win.canvas-zoom-set-8-to-1");
        zoomFixedMenu.append("4:1 (400%)", "win.canvas-zoom-set-4-to-1");
        zoomFixedMenu.append("2:1 (200%)", "win.canvas-zoom-set-2-to-1");
        zoomFixedMenu.append("1:1 (100%)", "win.canvas-zoom-set-1-to-1");
        zoomFixedMenu.append("1:2 (50%)", "win.canvas-zoom-set-1-to-2");
        zoomFixedMenu.append("1:4 (25%)", "win.canvas-zoom-set-1-to-4");
        zoomFixedMenu.append("1:8 (12.5%)", "win.canvas-zoom-set-1-to-8");
        zoomFixedMenu.append("1:16 (6.25%)", "win.canvas-zoom-set-1-to-16");
        zoomMenu.appendSection(null, zoomFixedMenu);
        Menu zoomSetMenu = new Menu();
        zoomSetMenu.append("Set Zoom", "win.canvas-zoom-set");
        zoomMenu.appendSection(null, zoomSetMenu);

        //Rotation
        Menu rotationMenu = new Menu();
        rotationMenu.append("Reset Rotation", "win.canvas-rotation-reset");
        Menu rotationFreeMenu = new Menu();
        rotationFreeMenu.append("Rotate 15° Clockwise", "win.canvas-rotate-cw-15");
        rotationFreeMenu.append("Rotate 15° Counter-Clockwise", "win.canvas-rotate-ccw-15");
        rotationFreeMenu.append("Rotate 90° Clockwise", "win.canvas-rotate-cw-90");
        rotationFreeMenu.append("Rotate 90° Counter-Clockwise", "win.canvas-rotate-ccw-90");
        rotationFreeMenu.append("Rotate 180°", "win.canvas-rotate-180");
        rotationMenu.appendSection(null, rotationFreeMenu);
        Menu rotationFixedMenu = new Menu();
        rotationFixedMenu.append("Set Rotation to 0°", "win.canvas-rotation-set-0");
        rotationFixedMenu.append("Set Rotation to 90°", "win.canvas-rotation-set-90");
        rotationFixedMenu.append("Set Rotation to 180°", "win.canvas-rotation-set-180");
        rotationFixedMenu.append("Set Rotation to 270°", "win.canvas-rotation-set-270");
        rotationMenu.appendSection(null, rotationFixedMenu);
        Menu rotationSetMenu = new Menu();
        rotationSetMenu.append("Set Rotation", "win.canvas-rotation-set");
        rotationMenu.appendSection(null, rotationSetMenu);
        Menu rotationSettingsMenu = new Menu();
        rotationSettingsMenu.append("Snap Rotation on Touch", "win.canvas-touch-rotation-snap");
        rotationMenu.appendSection(null, rotationSettingsMenu);

        //Flip
        Menu flipMenu = new Menu();
        flipMenu.append("Reset Flip", "win.canvas-flip-reset");
        Menu flipSimpleMenu = new Menu();
        flipSimpleMenu.append("Flip Horizontal", "win.canvas-flip-horizontal");
        flipSimpleMenu.append("Flip Vertical", "win.canvas-flip-vertical");
        flipMenu.appendSection(null, flipSimpleMenu);

        //Tiles
        Menu tilesMenu = new Menu();
        tilesMenu.append("Show Tiles", "win.canvas-show-tiles");
        Menu tilesFixedMenu = new Menu();
        tilesFixedMenu.append("1x1", "win.canvas-tiles-set-1x1");
        tilesFixedMenu.append("3x3", "win.canvas-tiles-set-3x3");
        tilesFixedMenu.append("5x5", "win.canvas-tiles-set-5x5");
        tilesFixedMenu.append("7x7", "win.canvas-tiles-set-7x7");
        tilesFixedMenu.append("9x9", "win.canvas-tiles-set-9x9");
        tilesMenu.appendSection(null, tilesFixedMenu);
        Menu tilesHorizontalFixedMenu = new Menu();
        tilesHorizontalFixedMenu.append("3x1", "win.canvas-tiles-set-3x1");
        tilesHorizontalFixedMenu.append("5x3", "win.canvas-tiles-set-5x3");
        tilesHorizontalFixedMenu.append("7x3", "win.canvas-tiles-set-7x3");
        tilesHorizontalFixedMenu.append("9x3", "win.canvas-tiles-set-9x3");
        tilesMenu.appendSection(null, tilesHorizontalFixedMenu);
        Menu tilesVerticalFixedMenu = new Menu();
        tilesVerticalFixedMenu.append("1x3", "win.canvas-tiles-set-1x3");
        tilesVerticalFixedMenu.append("3x5", "win.canvas-tiles-set-3x5");
        tilesVerticalFixedMenu.append("3x7", "win.canvas-tiles-set-3x7");
        tilesVerticalFixedMenu.append("3x9", "win.canvas-tiles-set-3x9");
        tilesMenu.appendSection(null, tilesVerticalFixedMenu);
        Menu tilesSetMenu = new Menu();
        tilesSetMenu.append("Set Tiles", "win.canvas-tiles-set");
        tilesMenu.appendSection(null, tilesSetMenu);

        //Grid
        Menu gridMenu = new Menu();
        gridMenu.append("Show Grid", "win.canvas-show-grid");
        gridMenu.append("Bold Lines", "win.canvas-grid-bold-lines");
        Menu gridFixedMenu = new Menu();
        gridFixedMenu.append("1x1", "win.canvas-grid-set-1x1");
        gridFixedMenu.append("8x8", "win.canvas-grid-set-8x8");
        gridFixedMenu.append("16x16", "win.canvas-grid-set-16x16");
        gridFixedMenu.append("32x32", "win.canvas-grid-set-32x32");
        gridFixedMenu.append("64x64", "win.canvas-grid-set-64x64");
        gridFixedMenu.append("128x128", "win.canvas-grid-set-128x128");
        gridMenu.appendSection(null, gridFixedMenu);
        Menu gridSetMenu = new Menu();
        gridSetMenu.append("Set Grid", "win.canvas-grid-set");
        gridMenu.appendSection(null, gridSetMenu);

        //Anchor points
        Menu anchorPointsMenu = new Menu();
        anchorPointsMenu.append("Show Anchor Points", "win.canvas-show-anchor-points");
        anchorPointsMenu.append("Drag Moving", "win.canvas-anchor-points-drag-moving");
        anchorPointsMenu.append("Drag Rotating", "win.canvas-anchor-points-drag-rotating");
        anchorPointsMenu.append("Touch", "win.canvas-anchor-points-touch");

        canvasMainMenu.appendSubmenu("View", viewMenu);
        canvasMainMenu.appendSubmenu("Position", positionMenu);
        canvasMainMenu.appendSubmenu("Zoom", zoomMenu);
        canvasMainMenu.appendSubmenu("Rotation", rotationMenu);
        canvasMainMenu.appendSubmenu("Flip", flipMenu);
        canvasMainMenu.appendSubmenu("Tiles", tilesMenu);
        canvasMainMenu.appendSubmenu("Grid", gridMenu);
        canvasMainMenu.appendSubmenu("Anchor Points", anchorPointsMenu);

        mainMenu.appendSection("Canvas", canvasMainMenu);

        popoverMenu.setMenuModel(mainMenu);
        viewButton.setPopover(popoverMenu);
    }

    public void setHeaderMode() {
        scrolledTabsBar.unparent();
        headerBarBox.append(scrolledTabsBar);
    }

    public void setWindowMode() {
        scrolledTabsBar.unparent();
        windowBarBox.append(scrolledTabsBar);
    }

    public void setTextMode() {
        setTextMode(fileButton, "File");
        setTextMode(editButton, "Edit");
        setTextMode(viewButton, "View");
        setTextMode(windowButton, "Windows");
        setTextMode(helpButton, "Help");
    }

    public void setIconMode() {
        setIconMode(fileButton, "document-open-symbolic", "File");
        setIconMode(editButton, "document-edit-symbolic", "Edit");
        setIconMode(viewButton, "view-reveal-symbolic", "View");
        setIconMode(windowButton, "window-new-symbolic", "Window");
        setIconMode(helpButton, "help-contents-symbolic", "Help");
    }

    private void setTextMode(MenuButton button, String text) {
        button.setIconName(null);
        button.setLabel(text);
        button.setTooltipText(text);
    }

    private void setIconMode(MenuButton button, String icon, String tooltip) {
        button.setLabel(null);
        button.setIconName(icon);
        button.setTooltipText(tooltip);
    }

    public Box getHeaderBarBox() {
        return headerBarBox;
    }

    public Box getWindowBarBox() {
        return windowBarBox;
    }
}
