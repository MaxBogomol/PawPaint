package dev.maxbogomol.paw_paint.gui.menu;

import dev.maxbogomol.paw_paint.PawPaint;
import dev.maxbogomol.paw_paint.gui.language.I18n;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import dev.maxbogomol.paw_paint.gui.window.dock_window.DockWindow;
import org.gnome.gio.Menu;
import org.gnome.gtk.*;

public class MainWindowMenu {
    private final MainWindow mainWindow;

    private final Box headerBarBox;
    private final Box windowBarBox;
    private final Box barBox;
    private final ScrolledWindow scrolledTabsBar;

    private final MenuButton singleButton;
    private final MenuButton fileButton;
    private final MenuButton editButton;
    private final MenuButton viewButton;
    private final MenuButton settingButton;
    private final MenuButton windowButton;
    private final MenuButton helpButton;

    private Menu viewMenu;
    private Menu settingMenu;
    private Menu windowMenu;

    private Menu mainWindowsListMenu;
    private Menu dockWindowsListMenu;

    public MainWindowMenu(MainWindow mainWindow) {
        this.mainWindow = mainWindow;

        headerBarBox = new Box(Orientation.HORIZONTAL, 0);

        windowBarBox = new Box(Orientation.HORIZONTAL, 0);
        windowBarBox.addCssClass("toolbar");

        barBox = new Box(Orientation.HORIZONTAL, 0);
        barBox.addCssClass("linked");

        scrolledTabsBar = new ScrolledWindow();
        scrolledTabsBar.setPolicy(PolicyType.AUTOMATIC, PolicyType.NEVER);
        scrolledTabsBar.setHexpand(true);

        singleButton = createTabButton();
        singleButton.setVisible(false);

        fileButton = createTabButton();
        editButton = createTabButton();
        viewButton = createTabButton();
        settingButton = createTabButton();
        windowButton = createTabButton();
        helpButton = createTabButton();

        barBox.append(singleButton);
        barBox.append(fileButton);
        barBox.append(editButton);
        barBox.append(viewButton);
        barBox.append(settingButton);
        barBox.append(windowButton);
        barBox.append(helpButton);

        scrolledTabsBar.setChild(barBox);

        createAllMenu();

        setIconMode();
    }

    private MenuButton createTabButton() {
        MenuButton button = new MenuButton();
        button.setHalign(Align.CENTER);
        button.setValign(Align.CENTER);
        return button;
    }

    private void createAllMenu() {
        createViewMenu();
        createSettingMenu();
        createWindowMenu();
        createSingleMenu();
    }

    private void createViewMenu() {
        PopoverMenu popoverMenu = new PopoverMenu();
        popoverMenu.setFlags(PopoverMenuFlags.NESTED);

        Menu mainMenu = new Menu();

        //Window
        Menu windowMainMenu = new Menu();
        windowMainMenu.append(I18n.get("menu.view.window.fullscreen"), "win.window-fullscreen");
        windowMainMenu.append(I18n.get("menu.view.window.transparent"), "win.window-transparent");

        //Menu bar
        Menu menuBarMenu = new Menu();

        Menu menuBarPositionMenu = new Menu();
        menuBarPositionMenu.append(I18n.get("menu.view.window.menu_bar.position.header"), "win.window-menu-position::header");
        menuBarPositionMenu.append(I18n.get("menu.view.window.menu_bar.position.window"), "win.window-menu-position::window");
        menuBarMenu.appendSection(I18n.get("menu.view.window.menu_bar.position"), menuBarPositionMenu);
        Menu menuBarLayoutMenu = new Menu();
        menuBarLayoutMenu.append(I18n.get("menu.view.window.menu_bar.layout.expanded"), "win.window-menu-layout::expanded");
        menuBarLayoutMenu.append(I18n.get("menu.view.window.menu_bar.layout.compact"), "win.window-menu-layout::compact");
        menuBarMenu.appendSection(I18n.get("menu.view.window.menu_bar.layout"), menuBarLayoutMenu);
        Menu menuBarStyleMenu = new Menu();
        menuBarStyleMenu.append(I18n.get("menu.view.window.menu_bar.style.text"), "win.window-menu-style::text");
        menuBarStyleMenu.append(I18n.get("menu.view.window.menu_bar.style.icons"), "win.window-menu-style::icons");
        menuBarMenu.appendSection(I18n.get("menu.view.window.menu_bar.style"), menuBarStyleMenu);

        windowMainMenu.appendSubmenu(I18n.get("menu.view.window.menu_bar"), menuBarMenu);

        mainMenu.appendSection(I18n.get("menu.view.window"), windowMainMenu);

        //Canvas
        Menu canvasMainMenu = new Menu();

        //View
        Menu viewMenu = new Menu();
        viewMenu.append(I18n.get("menu.view.canvas.view.reset"), "win.canvas-view-reset");
        Menu viewCanvasMenu = new Menu();
        viewCanvasMenu.append(I18n.get("menu.view.canvas.view.show_all"), "win.canvas-show-all");
        viewMenu.appendSection(null, viewCanvasMenu);

        //Position
        Menu positionMenu = new Menu();
        positionMenu.append(I18n.get("menu.view.canvas.position.reset"), "win.canvas-position-reset");
        positionMenu.append(I18n.get("menu.view.canvas.position.set"), "win.canvas-position-set");

        //Zoom
        Menu zoomMenu = new Menu();
        zoomMenu.append(I18n.get("menu.view.canvas.zoom.reset"), "win.canvas-zoom-reset");
        Menu zoomFreeMenu = new Menu();
        zoomFreeMenu.append(I18n.get("menu.view.canvas.zoom.in"), "win.canvas-zoom-in");
        zoomFreeMenu.append(I18n.get("menu.view.canvas.zoom.out"), "win.canvas-zoom-out");
        zoomMenu.appendSection(null, zoomFreeMenu);
        Menu zoomFitMenu = new Menu();
        zoomFitMenu.append(I18n.get("menu.view.canvas.zoom.fit_window"), "win.canvas-fit-to-window");
        zoomFitMenu.append(I18n.get("menu.view.canvas.zoom.fit_width"), "win.canvas-fit-to-window-width");
        zoomFitMenu.append(I18n.get("menu.view.canvas.zoom.fit_height"), "win.canvas-fit-to-window-height");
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
        zoomSetMenu.append(I18n.get("menu.view.canvas.zoom.set"), "win.canvas-zoom-set");
        zoomSetMenu.append(I18n.get("menu.view.canvas.zoom.set_ratio"), "win.canvas-zoom-set-ratio");
        zoomMenu.appendSection(null, zoomSetMenu);

        //Rotation
        Menu rotationMenu = new Menu();
        rotationMenu.append(I18n.get("menu.view.canvas.rotation.reset"), "win.canvas-rotation-reset");
        Menu rotationFreeMenu = new Menu();
        rotationFreeMenu.append(I18n.get("menu.view.canvas.rotation.rotate_cw_15"), "win.canvas-rotate-cw-15");
        rotationFreeMenu.append(I18n.get("menu.view.canvas.rotation.rotate_ccw_15"), "win.canvas-rotate-ccw-15");
        rotationFreeMenu.append(I18n.get("menu.view.canvas.rotation.rotate_cw_90"), "win.canvas-rotate-cw-90");
        rotationFreeMenu.append(I18n.get("menu.view.canvas.rotation.rotate_ccw_90"), "win.canvas-rotate-ccw-90");
        rotationFreeMenu.append(I18n.get("menu.view.canvas.rotation.rotate_180"), "win.canvas-rotate-180");
        rotationMenu.appendSection(null, rotationFreeMenu);
        Menu rotationFixedMenu = new Menu();
        rotationFixedMenu.append(I18n.get("menu.view.canvas.rotation.set_0"), "win.canvas-rotation-set-0");
        rotationFixedMenu.append(I18n.get("menu.view.canvas.rotation.set_90"), "win.canvas-rotation-set-90");
        rotationFixedMenu.append(I18n.get("menu.view.canvas.rotation.set_180"), "win.canvas-rotation-set-180");
        rotationFixedMenu.append(I18n.get("menu.view.canvas.rotation.set_270"), "win.canvas-rotation-set-270");
        rotationMenu.appendSection(null, rotationFixedMenu);
        Menu rotationSetMenu = new Menu();
        rotationSetMenu.append(I18n.get("menu.view.canvas.rotation.set"), "win.canvas-rotation-set");
        rotationMenu.appendSection(null, rotationSetMenu);
        Menu rotationSettingsMenu = new Menu();
        rotationSettingsMenu.append(I18n.get("menu.view.canvas.rotation.touch_snap"), "win.canvas-touch-rotation-snap");
        rotationMenu.appendSection(null, rotationSettingsMenu);

        //Flip
        Menu flipMenu = new Menu();
        flipMenu.append(I18n.get("menu.view.canvas.flip.reset"), "win.canvas-flip-reset");
        Menu flipSimpleMenu = new Menu();
        flipSimpleMenu.append(I18n.get("menu.view.canvas.flip.horizontal"), "win.canvas-flip-horizontal");
        flipSimpleMenu.append(I18n.get("menu.view.canvas.flip.vertical"), "win.canvas-flip-vertical");
        flipMenu.appendSection(null, flipSimpleMenu);

        //Tiles
        Menu tilesMenu = new Menu();
        tilesMenu.append(I18n.get("menu.view.canvas.tiles.show"), "win.canvas-show-tiles");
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
        tilesSetMenu.append(I18n.get("menu.view.canvas.tiles.set"), "win.canvas-tiles-set");
        tilesMenu.appendSection(null, tilesSetMenu);

        //Grid
        Menu gridMenu = new Menu();
        gridMenu.append(I18n.get("menu.view.canvas.grid.show"), "win.canvas-show-grid");
        gridMenu.append(I18n.get("menu.view.canvas.grid.bold"), "win.canvas-grid-bold-lines");
        Menu gridFixedMenu = new Menu();
        gridFixedMenu.append("1x1", "win.canvas-grid-set-1x1");
        gridFixedMenu.append("8x8", "win.canvas-grid-set-8x8");
        gridFixedMenu.append("16x16", "win.canvas-grid-set-16x16");
        gridFixedMenu.append("32x32", "win.canvas-grid-set-32x32");
        gridFixedMenu.append("64x64", "win.canvas-grid-set-64x64");
        gridFixedMenu.append("128x128", "win.canvas-grid-set-128x128");
        gridMenu.appendSection(null, gridFixedMenu);
        Menu gridSetMenu = new Menu();
        gridSetMenu.append(I18n.get("menu.view.canvas.grid.set"), "win.canvas-grid-set");
        gridMenu.appendSection(null, gridSetMenu);

        //Anchor points
        Menu anchorPointsMenu = new Menu();
        anchorPointsMenu.append(I18n.get("menu.view.canvas.anchor_points.show"), "win.canvas-show-anchor-points");
        anchorPointsMenu.append(I18n.get("menu.view.canvas.anchor_points.drag_moving"), "win.canvas-anchor-points-drag-moving");
        anchorPointsMenu.append(I18n.get("menu.view.canvas.anchor_points.drag_rotating"), "win.canvas-anchor-points-drag-rotating");
        anchorPointsMenu.append(I18n.get("menu.view.canvas.anchor_points.touch"), "win.canvas-anchor-points-touch");

        canvasMainMenu.appendSubmenu(I18n.get("menu.view.canvas.view"), viewMenu);
        canvasMainMenu.appendSubmenu(I18n.get("menu.view.canvas.position"), positionMenu);
        canvasMainMenu.appendSubmenu(I18n.get("menu.view.canvas.zoom"), zoomMenu);
        canvasMainMenu.appendSubmenu(I18n.get("menu.view.canvas.rotation"), rotationMenu);
        canvasMainMenu.appendSubmenu(I18n.get("menu.view.canvas.flip"), flipMenu);
        canvasMainMenu.appendSubmenu(I18n.get("menu.view.canvas.tiles"), tilesMenu);
        canvasMainMenu.appendSubmenu(I18n.get("menu.view.canvas.grid"), gridMenu);
        canvasMainMenu.appendSubmenu(I18n.get("menu.view.canvas.anchor_points"), anchorPointsMenu);

        mainMenu.appendSection(I18n.get("menu.view.canvas"), canvasMainMenu);

        popoverMenu.setMenuModel(mainMenu);
        viewButton.setPopover(popoverMenu);

        this.viewMenu = mainMenu;
    }

    private void createSettingMenu() {
        PopoverMenu popoverMenu = new PopoverMenu();
        popoverMenu.setFlags(PopoverMenuFlags.NESTED);

        Menu mainMenu = new Menu();
        mainMenu.append(I18n.get("menu.setting.configure"), "win.open-settings");

        popoverMenu.setMenuModel(mainMenu);
        settingButton.setPopover(popoverMenu);

        this.settingMenu = mainMenu;
    }

    private void createWindowMenu() {
        PopoverMenu popoverMenu = new PopoverMenu();
        popoverMenu.setFlags(PopoverMenuFlags.NESTED);

        Menu mainMenu = new Menu();
        mainMenu.append(I18n.get("menu.window.new_window"), "win.new-window");

        mainWindowsListMenu = new Menu();
        setupMainWindowsListMenu();

        dockWindowsListMenu = new Menu();
        setupDockWindowsListMenu();

        mainMenu.appendSubmenu(I18n.get("menu.window.windows"), mainWindowsListMenu);
        mainMenu.appendSubmenu(I18n.get("menu.window.dock_windows"), dockWindowsListMenu);

        popoverMenu.setMenuModel(mainMenu);
        windowButton.setPopover(popoverMenu);

        this.windowMenu = mainMenu;
    }

    public void updateWindowMenu() {
        setupMainWindowsListMenu();
        setupDockWindowsListMenu();
    }

    private void setupMainWindowsListMenu() {
        mainWindowsListMenu.removeAll();
        int i = 0;
        for (MainWindow mainWindow : PawPaint.getInstance().getMainWindows()) {
            mainWindowsListMenu.append(mainWindow.getTitle(), "win.activate-main-window(" + i + ")");
            i++;
        }
    }

    private void setupDockWindowsListMenu() {
        dockWindowsListMenu.removeAll();
        int i = 0;
        for (DockWindow dockWindow : mainWindow.getFloatingDockWindows()) {
            dockWindowsListMenu.append(dockWindow.getWindow().getTitle(), "win.activate-dock-window(" + i + ")");
            i++;
        }
    }

    private void createSingleMenu() {
        PopoverMenu popoverMenu = new PopoverMenu();
        popoverMenu.setFlags(PopoverMenuFlags.NESTED);

        Menu mainMenu = new Menu();

        Menu allMenu = new Menu();
        allMenu.appendSubmenu(I18n.get("menu.view"), viewMenu);
        allMenu.appendSubmenu(I18n.get("menu.setting"), settingMenu);
        allMenu.appendSubmenu(I18n.get("menu.window"), windowMenu);
        mainMenu.appendSection(null, allMenu);

        popoverMenu.setMenuModel(allMenu);
        singleButton.setPopover(popoverMenu);
    }

    public void updateLanguage() {
        createAllMenu();
    }

    public void setHeaderMode() {
        scrolledTabsBar.unparent();
        headerBarBox.append(scrolledTabsBar);
    }

    public void setWindowMode() {
        scrolledTabsBar.unparent();
        windowBarBox.append(scrolledTabsBar);
    }

    public void setLayoutButtonMode(boolean single) {
        singleButton.setVisible(single);
        fileButton.setVisible(!single);
        editButton.setVisible(!single);
        viewButton.setVisible(!single);
        settingButton.setVisible(!single);
        windowButton.setVisible(!single);
        helpButton.setVisible(!single);
    }

    public void setCompactButtonMode() {
        setLayoutButtonMode(true);
    }

    public void setExpandedButtonMode() {
        setLayoutButtonMode(false);
    }

    public void setTextMode() {
        setTextMode(singleButton, I18n.get("menu.menu"));
        setTextMode(fileButton, I18n.get("menu.file"));
        setTextMode(editButton, I18n.get("menu.edit"));
        setTextMode(viewButton, I18n.get("menu.view"));
        setTextMode(settingButton, I18n.get("menu.setting"));
        setTextMode(windowButton, I18n.get("menu.window"));
        setTextMode(helpButton, I18n.get("menu.help"));
    }

    public void setIconMode() {
        setIconMode(singleButton, "open-menu-symbolic", I18n.get("menu.menu"));
        setIconMode(fileButton, "document-open-symbolic", I18n.get("menu.file"));
        setIconMode(editButton, "document-edit-symbolic", I18n.get("menu.edit"));
        setIconMode(viewButton, "view-reveal-symbolic", I18n.get("menu.view"));
        setIconMode(settingButton, "preferences-system-symbolic", I18n.get("menu.setting"));
        setIconMode(windowButton, "window-new-symbolic", I18n.get("menu.window"));
        setIconMode(helpButton, "help-contents-symbolic", I18n.get("menu.help"));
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
