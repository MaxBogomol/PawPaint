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
        viewMainMenu.append("Fit to Window Width", "win.canvas-fit-to-window-width");
        viewMainMenu.append("Fit to Window Height", "win.canvas-fit-to-window-height");
        viewMainMenu.append("Center Canvas", "win.canvas-reset-position");
        viewMainMenu.append("Reset view", "win.canvas-reset-view");

        viewPopoverMenu.setMenuModel(viewMainMenu);
        viewButton.setPopover(viewPopoverMenu);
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
