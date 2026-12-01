package dev.maxbogomol.paw_paint.gui.menu;

import org.gnome.gio.Menu;
import org.gnome.gtk.*;

public class MainWindowMenu {
    private final Box headerBarBox;
    private final Box headerTabsBarBox;
    private final Box barBox;
    private final Box tabsBarBox;
    private final ScrolledWindow scrolledTabsBar;

    private final MenuButton fileTabButton;
    private final MenuButton editTabButton;
    private final MenuButton viewTabButton;
    private final MenuButton windowTabButton;
    private final MenuButton helpTabButton;

    public MainWindowMenu() {
        headerBarBox = new Box(Orientation.HORIZONTAL, 0);

        headerTabsBarBox = new Box(Orientation.HORIZONTAL, 0);
        headerTabsBarBox.addCssClass("linked");

        barBox = new Box(Orientation.HORIZONTAL, 0);
        barBox.addCssClass("toolbar");

        tabsBarBox = new Box(Orientation.HORIZONTAL, 0);
        tabsBarBox.addCssClass("linked");

        scrolledTabsBar = new ScrolledWindow();
        scrolledTabsBar.setPolicy(PolicyType.AUTOMATIC, PolicyType.NEVER);
        scrolledTabsBar.setHexpand(true);

        fileTabButton = createTabButton();
        editTabButton = createTabButton();
        viewTabButton = createTabButton();
        windowTabButton = createTabButton();
        helpTabButton = createTabButton();

        createViewMenu();

        setIconMode();
    }

    private MenuButton createTabButton() {
        MenuButton button = new MenuButton();
        button.setHalign(Align.CENTER);
        button.setValign(Align.CENTER);
        return button;
    }

    private void createViewMenu() {
        PopoverMenu viewPopoverMenu = new PopoverMenu();
        viewPopoverMenu.setFlags(PopoverMenuFlags.NESTED);

        Menu viewMainMenu = new Menu();
        viewMainMenu.append("Fullscreen", "win.toggle-fullscreen");
        viewMainMenu.append("Zoom In", "win.canvas-zoom-in");
        viewMainMenu.append("Zoom Out", "win.canvas-zoom-out");
        viewMainMenu.append("Zoom Reset", "win.canvas-zoom-reset");
        viewMainMenu.append("Fit to Window", "win.canvas-fit-to-window");
        viewMainMenu.append("Center Canvas", "win.canvas-reset-position");
        viewMainMenu.append("Reset view", "win.canvas-reset-view");

        viewPopoverMenu.setMenuModel(viewMainMenu);
        viewTabButton.setPopover(viewPopoverMenu);
    }

    private void setUnparent() {
        scrolledTabsBar.setChild(null);
        headerTabsBarBox.unparent();
        tabsBarBox.unparent();
        scrolledTabsBar.unparent();
        fileTabButton.unparent();
        editTabButton.unparent();
        viewTabButton.unparent();
        windowTabButton.unparent();
        helpTabButton.unparent();
    }

    public void setHeaderMode() {
        setUnparent();
        headerBarBox.append(scrolledTabsBar);
        scrolledTabsBar.setChild(headerTabsBarBox);
        headerTabsBarBox.append(fileTabButton);
        headerTabsBarBox.append(editTabButton);
        headerTabsBarBox.append(viewTabButton);
        headerTabsBarBox.append(windowTabButton);
        headerTabsBarBox.append(helpTabButton);
    }

    public void setWindowMode() {
        setUnparent();
        barBox.append(scrolledTabsBar);
        scrolledTabsBar.setChild(tabsBarBox);
        tabsBarBox.append(fileTabButton);
        tabsBarBox.append(editTabButton);
        tabsBarBox.append(viewTabButton);
        tabsBarBox.append(windowTabButton);
        tabsBarBox.append(helpTabButton);
    }

    public void setTextMode() {
        setTextMode(fileTabButton, "File");
        setTextMode(editTabButton, "Edit");
        setTextMode(viewTabButton, "View");
        setTextMode(windowTabButton, "Windows");
        setTextMode(helpTabButton, "Help");
    }

    public void setIconMode() {
        setIconMode(fileTabButton, "document-open-symbolic", "File");
        setIconMode(editTabButton, "document-edit-symbolic", "Edit");
        setIconMode(viewTabButton, "view-reveal-symbolic", "View");
        setIconMode(windowTabButton, "window-new-symbolic", "Window");
        setIconMode(helpTabButton, "help-contents-symbolic", "Help");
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

    public Box getBarBox() {
        return barBox;
    }
}
