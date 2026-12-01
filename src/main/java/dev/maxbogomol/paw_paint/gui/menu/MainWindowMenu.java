package dev.maxbogomol.paw_paint.gui.menu;

import org.gnome.gtk.*;

public class MainWindowMenu {
    private final Box headerBarBox;
    private final Box headerTabsBarBox;
    private final Box barBox;
    private final Box tabsBarBox;
    private final ScrolledWindow scrolledTabsBar;

    private final Button fileTabButton;
    private final Button editTabButton;
    private final Button viewTabButton;
    private final Button windowTabButton;
    private final Button helpTabButton;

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

        setIconMode();
    }

    private Button createTabButton() {
        Button button = new Button();
        button.setHalign(Align.CENTER);
        button.setValign(Align.CENTER);
        return button;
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

    private void setTextMode(Button button, String text) {
        button.setIconName(null);
        button.setLabel(text);
        button.setTooltipText(text);
    }

    private void setIconMode(Button button, String icon, String tooltip) {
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
