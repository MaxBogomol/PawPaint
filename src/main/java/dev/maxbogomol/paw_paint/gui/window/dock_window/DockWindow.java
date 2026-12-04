package dev.maxbogomol.paw_paint.gui.window.dock_window;

import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import dev.maxbogomol.paw_paint.gui.window.dock_window.dock_panel.IDockPanel;
import dev.maxbogomol.paw_paint.gui.util.GuiUtil;
import dev.maxbogomol.paw_paint.gui.widget.DockTabButton;
import org.gnome.gdk.ContentProvider;
import org.gnome.gdk.Drag;
import org.gnome.gdk.DragAction;
import org.gnome.gio.Menu;
import org.gnome.gio.SimpleAction;
import org.gnome.gio.SimpleActionGroup;
import org.gnome.glib.Variant;
import org.gnome.gobject.Value;
import org.gnome.gtk.*;
import org.gnome.pango.EllipsizeMode;
import org.javagi.glib.types.VariantTypes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DockWindow {
    private static final int STANDARD_WIDTH = 256;
    private static final int STANDARD_HEIGHT = 384;

    private final List<IDockPanel> dockPanels = new ArrayList<>();
    private IDockPanel activeDockPanel;

    private final Window mainWindow;
    private final Window window;
    private final HeaderBar headerBar;
    private final Box mainWidgetBox;
    private final boolean isWindow;

    private final Label titleLabel;
    private final Button icon;
    private final MenuButton settingsButton;

    private final CenterBox headerBarBox;
    private final Separator headerBarSeparator;

    private final Box barBox;
    private final Box tabsBarBox;
    private final Box settingsBox;
    private final ScrolledWindow scrolledTabsBar;
    private final Stack mainStack;
    private final Box mainBox;
    private final Separator mainSeparator;

    private Menu settingsPositionMenu;
    private Menu dockPanelCurrentMenu;
    private Menu dockPanelListMenu;

    private SimpleAction settingsPositionAction;
    private SimpleAction headerBarShowAction;
    private SimpleAction barPositionAction;
    private SimpleAction barAlignAction;
    private SimpleAction dockPanelsAnimationAction;
    private SimpleAction selectDockPanelAction;

    private PositionType barPosition = PositionType.TOP;

    private Align settingsPosition = Align.END;
    private boolean headerBarShow = true;
    private Orientation barOrientation = Orientation.HORIZONTAL;
    private Align barAlign = Align.START;
    private boolean barBoxPositionFront = true;
    private StackTransitionType dockPanelsAnimation = StackTransitionType.SLIDE_LEFT_RIGHT;

    public DockWindow(Window mainWindow, boolean isWindow) {
        this.mainWindow = mainWindow;
        this.isWindow = isWindow;

        titleLabel = new Label();
        titleLabel.setEllipsize(EllipsizeMode.END);
        titleLabel.addCssClass("title");

        icon = Button.fromIconName("edit-cut-symbolic");
        icon.addCssClass("circular");
        icon.addCssClass("flat");

        settingsButton = new MenuButton();
        settingsButton.setIconName("open-menu-symbolic");
        settingsButton.setTooltipText("Settings");
        settingsButton.addCssClass("flat");

        headerBarBox = new CenterBox();
        headerBarBox.addCssClass("toolbar");
        headerBarSeparator = new Separator();

        mainStack = new Stack();
        mainStack.addCssClass("toolbar");

        barBox = new Box(Orientation.HORIZONTAL, 0);
        barBox.addCssClass("toolbar");

        tabsBarBox = new Box(Orientation.HORIZONTAL, 0);
        tabsBarBox.addCssClass("linked");

        DropTarget dropTarget = new DropTarget(DockTabButton.getType(), DragAction.MOVE);
        dropTarget.onDrop(this::onTabDrop);
        tabsBarBox.addController(dropTarget);

        scrolledTabsBar = new ScrolledWindow();
        scrolledTabsBar.setChild(tabsBarBox);

        settingsBox = new Box(Orientation.HORIZONTAL, 0);
        settingsBox.append(settingsButton);

        mainBox = new Box(Orientation.VERTICAL, 0);
        mainBox.addCssClass("view");
        mainSeparator = new Separator();

        window = new Window();
        headerBar = new HeaderBar();

        mainWidgetBox = new Box(Orientation.VERTICAL, 0);

        if (isWindow) {
            window.setDefaultSize(STANDARD_WIDTH, STANDARD_HEIGHT);
            window.setTitlebar(headerBar);
            window.setChild(mainBox);
            window.setTransientFor(mainWindow);
            window.present();
            headerBar.setTitleWidget(titleLabel);
            headerBar.packStart(icon);
        } else {
            mainWidgetBox.append(headerBarBox);
            mainWidgetBox.append(headerBarSeparator);
            mainWidgetBox.append(mainBox);
            headerBarBox.setCenterWidget(titleLabel);
            headerBarBox.setStartWidget(icon);
        }

        setTitle("Dock window");

        if (!isWindow) {
            headerBarShow = false;
        }

        createSettingsMenu();
        createSettingsMenuActions();

        setupSettingsPosition();
        setupBarOrientation();
        setupBarBoxPosition();
        setupDockPanelsAnimation();
        setupHeaderBarShow();
    }

    public DockWindow(Window mainWindow) {
        this(mainWindow, true);
    }

    private void createSettingsMenu() {
        PopoverMenu popoverMenu = new PopoverMenu();
        popoverMenu.setFlags(PopoverMenuFlags.NESTED);

        Menu mainMenu = new Menu();

        //Menu
        Menu menuMenu = new Menu();

        settingsPositionMenu = new Menu();
        setupSettingsPositionMenu(headerBarShow);
        menuMenu.appendSection("Position", settingsPositionMenu);

        //Header bar
        Menu headerBarMenu = new Menu();

        Menu headerBarVisibilityMenu = new Menu();
        headerBarVisibilityMenu.append("Show", "menu.header-show::show");
        headerBarVisibilityMenu.append("Hide", "menu.header-show::hide");
        headerBarMenu.appendSection("Visibility", headerBarVisibilityMenu);

        //Bar
        Menu barMenu = new Menu();

        Menu barPositionMenu = new Menu();
        barPositionMenu.append("Left", "menu.bar-position::left");
        barPositionMenu.append("Right", "menu.bar-position::right");
        barPositionMenu.append("Top", "menu.bar-position::top");
        barPositionMenu.append("Bottom", "menu.bar-position::bottom");
        barMenu.appendSection("Position", barPositionMenu);
        Menu barAlignMenu = new Menu();
        barAlignMenu.append("Start", "menu.bar-align::start");
        barAlignMenu.append("Center", "menu.bar-align::center");
        barAlignMenu.append("End", "menu.bar-align::end");
        barMenu.appendSection("Align", barAlignMenu);

        //Workspace
        Menu workspaceMenu = new Menu();

        Menu dockPanelsAnimationMenu = new Menu();
        dockPanelsAnimationMenu.append("None", "menu.dock-panels-animation::none");
        dockPanelsAnimationMenu.append("Fade", "menu.dock-panels-animation::fade");
        dockPanelsAnimationMenu.append("Left-Right", "menu.dock-panels-animation::left-right");
        dockPanelsAnimationMenu.append("Up-Down", "menu.dock-panels-animation::up-down");
        workspaceMenu.appendSection("Animation", dockPanelsAnimationMenu);

        //Dock-panels
        Menu dockPanelsMenu = new Menu();

        dockPanelCurrentMenu = new Menu();
        dockPanelsMenu.appendSection(null, dockPanelCurrentMenu);

        dockPanelListMenu = new Menu();
        dockPanelsMenu.appendSection(null, dockPanelListMenu);

        //Main
        mainMenu.appendSubmenu("Menu", menuMenu);
        if (!isWindow) mainMenu.appendSubmenu("Header",  headerBarMenu);
        mainMenu.appendSubmenu("Bar", barMenu);
        mainMenu.appendSubmenu("Workspace", workspaceMenu);
        mainMenu.appendSubmenu("Dock-panels", dockPanelsMenu);

        popoverMenu.setMenuModel(mainMenu);
        settingsButton.setPopover(popoverMenu);
    }

    private void setupSettingsPositionMenu(boolean header) {
        settingsPositionMenu.removeAll();
        settingsPositionMenu.append("Start", "menu.settings-position::start");
        settingsPositionMenu.append("End", "menu.settings-position::end");
        if (header) settingsPositionMenu.append("Header", "menu.settings-position::header");
    }

    private void setupDockPanelCurrentMenu() {
        dockPanelCurrentMenu.removeAll();
        if (activeDockPanel.getMenu() == null) {
            dockPanelCurrentMenu.append(activeDockPanel.getTitle(), "menu.null");
        } else {
            dockPanelCurrentMenu.appendSubmenu(activeDockPanel.getTitle(), activeDockPanel.getMenu());
        }
    }

    private void setupDockPanelListMenu() {
        dockPanelListMenu.removeAll();
        int i = 0;
        for (IDockPanel dockPanel : dockPanels) {
            dockPanelListMenu.append(dockPanel.getTitle(), "menu.select-dock-panel(" + i + ")");
            i++;
        }
    }

    private void createSettingsMenuActions() {
        settingsPositionAction = SimpleAction.stateful("settings-position", VariantTypes.STRING, Variant.string("end"));
        settingsPositionAction.onChangeState(this::setSettingsPosition);

        headerBarShowAction = SimpleAction.stateful("header-show", VariantTypes.STRING, Variant.string("hide"));
        headerBarShowAction.onChangeState(this::setHeaderBarShow);

        barPositionAction = SimpleAction.stateful("bar-position", VariantTypes.STRING, Variant.string("top"));
        barPositionAction.onChangeState(this::setBarPosition);

        barAlignAction = SimpleAction.stateful("bar-align", VariantTypes.STRING, Variant.string("start"));
        barAlignAction.onChangeState(this::setBarAlign);

        dockPanelsAnimationAction = SimpleAction.stateful("dock-panels-animation", VariantTypes.STRING, Variant.string("left-right"));
        dockPanelsAnimationAction.onChangeState(this::setDockPanelsAnimation);

        selectDockPanelAction = SimpleAction.stateful("select-dock-panel", VariantTypes.INT32, Variant.int32(0));
        selectDockPanelAction.onChangeState(this::setSelectDockPanel);

        SimpleActionGroup actionGroup = new SimpleActionGroup();
        actionGroup.addAction(settingsPositionAction);
        actionGroup.addAction(headerBarShowAction);
        actionGroup.addAction(barPositionAction);
        actionGroup.addAction(barAlignAction);
        actionGroup.addAction(dockPanelsAnimationAction);
        actionGroup.addAction(selectDockPanelAction);

        settingsButton.insertActionGroup("menu", actionGroup);
    }

    private void setupSettingsPosition(Align align) {
        scrolledTabsBar.unparent();
        settingsBox.unparent();
        headerBarBox.setEndWidget(null);
        settingsButton.setHasFrame(true);

        switch (align) {
            case START: {
                barBox.append(settingsBox);
                barBox.append(scrolledTabsBar);
                break;
            }
            case END: {
                barBox.append(scrolledTabsBar);
                barBox.append(settingsBox);
                break;
            }
            case CENTER: {
                barBox.append(scrolledTabsBar);
                if (isWindow) {
                    headerBar.packEnd(settingsBox);
                    settingsButton.setHasFrame(false);
                } else {
                    headerBarBox.setEndWidget(settingsBox);
                }
                break;
            }
        }
    }

    private void setupHeaderBarShow(boolean show) {
        headerBarBox.setVisible(show);
        headerBarSeparator.setVisible(show);
    }

    private void setupBarOrientation(Orientation orientation, Align align) {
        barBox.setOrientation(orientation);
        tabsBarBox.setOrientation(orientation);
        mainBox.setOrientation(GuiUtil.oppositeOrientation(orientation));

        if (orientation == Orientation.HORIZONTAL) {
            tabsBarBox.setHexpand(true);
            tabsBarBox.setVexpand(false);
            tabsBarBox.setHalign(align);
            tabsBarBox.setValign(Align.FILL);

            scrolledTabsBar.setPolicy(PolicyType.AUTOMATIC, PolicyType.NEVER);

            mainBox.setOrientation(Orientation.VERTICAL);
        } else {
            tabsBarBox.setHexpand(false);
            tabsBarBox.setVexpand(true);
            tabsBarBox.setHalign(Align.FILL);
            tabsBarBox.setValign(align);

            scrolledTabsBar.setPolicy(PolicyType.NEVER, PolicyType.AUTOMATIC);
        }
    }

    private void setupBarBoxPosition(boolean front) {
        barBox.unparent();
        mainSeparator.unparent();
        mainStack.unparent();

        if (front) {
            mainBox.append(barBox);
            mainBox.append(mainSeparator);
            mainBox.append(mainStack);
        } else {
            mainBox.append(mainStack);
            mainBox.append(mainSeparator);
            mainBox.append(barBox);
        }
    }

    private void setupDockPanelsAnimation(StackTransitionType stackTransitionType) {
        mainStack.setTransitionType(stackTransitionType);
    }

    private void applyBarPosition(PositionType positionType) {
        switch (positionType) {
            case LEFT: {
                barOrientation = Orientation.VERTICAL;
                barBoxPositionFront = true;
                break;
            }
            case RIGHT: {
                barOrientation = Orientation.VERTICAL;
                barBoxPositionFront = false;
                break;
            }
            case TOP: {
                barOrientation = Orientation.HORIZONTAL;
                barBoxPositionFront = true;
                break;
            }
            case BOTTOM: {
                barOrientation = Orientation.HORIZONTAL;
                barBoxPositionFront = false;
                break;
            }
        }
    }

    private void setupSettingsPosition() {
        setupSettingsPosition(settingsPosition);
    }

    private void setupHeaderBarShow() {
        setupHeaderBarShow(headerBarShow);
    }

    private void setupBarOrientation() {
        setupBarOrientation(barOrientation, barAlign);
    }

    private void setupBarBoxPosition() {
        setupBarBoxPosition(barBoxPositionFront);
    }

    private void applyBarPosition() {
        applyBarPosition(barPosition);
    }

    private void setupDockPanelsAnimation() {
        setupDockPanelsAnimation(dockPanelsAnimation);
    }

    private void setTitle(String title) {
        window.setTitle(title);
        titleLabel.setText(title);
        icon.setTooltipMarkup(title);
    }

    public void setActiveDockPanel(IDockPanel dockPanel) {
        activeDockPanel = dockPanel;
        icon.setIconName(dockPanel.getIcon());
        mainStack.setVisibleChild(dockPanel.getWidget());
        setTitle(dockPanel.getTitle());

        int index = dockPanels.indexOf(dockPanel);
        if (index != -1) selectDockPanelAction.setState(Variant.int32(index));
        setupDockPanelCurrentMenu();
    }

    public void addDockPanel(IDockPanel dockPanel) {
        boolean empty = dockPanels.isEmpty();
        dockPanels.add(dockPanel);

        createTab(dockPanel);

        if (empty) {
            setActiveDockPanel(dockPanel);
            setupDockPanelListMenu();
        }
    }

    public void addDockPanel(IDockPanel dockPanel, int index) {
        boolean empty = dockPanels.isEmpty();
        if (empty) {
            dockPanels.add(dockPanel);
            createTab(dockPanel);
        } else {
            dockPanels.add(index, dockPanel);
            recreateTabs();
        }

        if (empty) {
            setActiveDockPanel(dockPanel);
            setupDockPanelListMenu();
        }
    }

    public void removeDockPanel(IDockPanel dockPanel) {
        dockPanels.remove(dockPanel);

        recreateTabs();

        if (!dockPanels.isEmpty()) {
            if (activeDockPanel == dockPanel) {
                setActiveDockPanel(dockPanels.getFirst());
            }
        } else {
            window.close();
            mainWidgetBox.unparent();
        }
    }

    public List<IDockPanel> getDockPanels() {
        return dockPanels;
    }

    public Box getMainWidgetBox() {
        return mainWidgetBox;
    }

    public boolean getIsWindow() {
        return isWindow;
    }

    private void createTab(IDockPanel dockPanel) {
        mainStack.addChild(dockPanel.getWidget());

        DockTabButton tabButton = new DockTabButton();
        tabButton.setIconName(dockPanel.getIcon());
        tabButton.setTooltipText(dockPanel.getTitle());
        tabButton.setHalign(Align.CENTER);
        tabButton.setValign(Align.CENTER);

        tabButton.setDockWindow(this);
        tabButton.setDockPanel(dockPanel);

        tabsBarBox.append(tabButton);

        tabButton.onClicked(() -> onTabClicked(dockPanel));

        DragSource dragSource = new DragSource();
        Value valueSource = new Value();
        valueSource.init(DockTabButton.getType());
        valueSource.setObject(tabButton);

        dragSource.setContent(ContentProvider.forValue(valueSource));
        dragSource.setActions(DragAction.MOVE);
        dragSource.onDragBegin((drag) -> onTabDragBegin(drag, dockPanel));
        dragSource.onDragEnd((drag, success) -> onTabDragEnd(drag, success, dockPanel));

        tabButton.addController(dragSource);
    }

    private void recreateTabs() {
        Widget child;
        while ((child = tabsBarBox.getFirstChild()) != null) {
            tabsBarBox.remove(child);
        }
        while ((child = mainStack.getFirstChild()) != null) {
            mainStack.remove(child);
        }

        for (IDockPanel dockPanel : dockPanels) {
            createTab(dockPanel);
        }

        setupDockPanelListMenu();
    }

    private void onTabClicked(IDockPanel dockPanel) {
        setActiveDockPanel(dockPanel);
    }

    private void onTabDragBegin(Drag drag, IDockPanel dockPanel) {
        if (drag != null) {
            Button dragButton = Button.fromIconName(dockPanel.getIcon());
            DragIcon dragIcon = DragIcon.getForDrag(drag);
            dragIcon.setChild(dragButton);
        }
    }

    private void onTabDragEnd(Drag drag, boolean success, IDockPanel dockPanel) {
        if (!success) {
            if (dockPanels.size() > 1 || !isWindow) {
                removeDockPanel(dockPanel);

                DockWindow newWindow = new DockWindow(this.mainWindow);
                newWindow.addDockPanel(dockPanel);
            }

            if (drag != null) {
                drag.dropDone(true);
            }
        }
    }

    private boolean onTabDrop(Value value, double x, double y) {
        if (value != null) {
            if (value.getObject() instanceof DockTabButton tabButton) {
                DockWindow dockWindow = tabButton.getDockWindow();
                IDockPanel dockPanel = tabButton.getDockPanel();
                int width = tabsBarBox.getWidth();
                int height = tabsBarBox.getHeight();
                int size = getDockPanels().size();
                boolean add = true;

                double pos = (tabsBarBox.getOrientation() == Orientation.HORIZONTAL) ? x : y;
                double posTotal = (tabsBarBox.getOrientation() == Orientation.HORIZONTAL) ? width : height;
                int index = (posTotal > 0) ? (int) Math.round(pos / posTotal * size) : 0;
                index = Math.clamp(index, 0, size);

                if (dockWindow == this) {
                    int oldIndex = dockPanels.indexOf(dockPanel);
                    if (oldIndex < index) index--;
                    index = Math.clamp(index, 0, dockPanels.size() - 1);

                    if (dockPanels.size() == 1) add = false;
                }

                if (add) {
                    dockWindow.removeDockPanel(dockPanel);
                    addDockPanel(dockPanel, index);
                    setActiveDockPanel(dockPanel);
                }
                return true;
            }
        }
        return false;
    }

    private void setSettingsPosition(Variant value) {
        if (value != null) {
            String state = value.getString(null);
            settingsPositionAction.setState(Variant.string(state));

            switch (state) {
                case "start": {
                    settingsPosition = Align.START;
                    break;
                }
                case "end": {
                    settingsPosition = Align.END;
                    break;
                }
                case "header": {
                    settingsPosition = Align.CENTER;
                    break;
                }
            }

            setupSettingsPosition();
        }
    }

    private void setHeaderBarShow(Variant value) {
        if (value != null) {
            String state = value.getString(null);
            headerBarShowAction.setState(Variant.string(state));

            switch (state) {
                case "show": {
                    headerBarShow = true;
                    break;
                }
                case "hide": {
                    headerBarShow = false;
                    if (settingsPosition == Align.CENTER) {
                        settingsPosition = Align.END;
                        settingsPositionAction.setState(Variant.string("end"));
                        setupSettingsPosition();
                    }
                    break;
                }
            }

            setupSettingsPositionMenu(headerBarShow);
            setupHeaderBarShow();
        }
    }

    private void setBarPosition(Variant value) {
        if (value != null) {
            String state = value.getString(null);
            barPositionAction.setState(Variant.string(state));

            switch (state) {
                case "left": {
                    barPosition = PositionType.LEFT;
                    break;
                }
                case "right": {
                    barPosition = PositionType.RIGHT;
                    break;
                }
                case "top": {
                    barPosition = PositionType.TOP;
                    break;
                }
                case "bottom": {
                    barPosition = PositionType.BOTTOM;
                    break;
                }
            }

            applyBarPosition();
            setupBarOrientation();
            setupBarBoxPosition();
        }
    }

    private void setBarAlign(Variant value) {
        if (value != null) {
            String state = value.getString(null);
            barAlignAction.setState(Variant.string(state));

            switch (state) {
                case "start": {
                    barAlign = Align.START;
                    break;
                }
                case "center": {
                    barAlign = Align.CENTER;
                    break;
                }
                case "end": {
                    barAlign = Align.END;
                    break;
                }
            }

            setupBarOrientation();
        }
    }

    private void setDockPanelsAnimation(Variant value) {
        if (value != null) {
            String state = value.getString(null);
            dockPanelsAnimationAction.setState(Variant.string(state));

            switch (state) {
                case "none": {
                    dockPanelsAnimation = StackTransitionType.NONE;
                    break;
                }
                case "fade": {
                    dockPanelsAnimation = StackTransitionType.CROSSFADE;
                    break;
                }
                case "left-right": {
                    dockPanelsAnimation = StackTransitionType.SLIDE_LEFT_RIGHT;
                    break;
                }
                case "up-down": {
                    dockPanelsAnimation = StackTransitionType.SLIDE_UP_DOWN;
                    break;
                }
            }

            setupDockPanelsAnimation();
        }
    }

    private void setSelectDockPanel(Variant value) {
        if (value != null) {
            int state = value.getInt32();
            selectDockPanelAction.setState(Variant.int32(state));

            IDockPanel dockPanel = dockPanels.get(state);
            if (dockPanel != null) {
                setActiveDockPanel(dockPanel);
            }
        }
    }
}
