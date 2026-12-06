package dev.maxbogomol.paw_paint.gui.window.dock_window;

import dev.maxbogomol.paw_paint.gui.widget.DockTabButton;
import dev.maxbogomol.paw_paint.gui.widget.ResizableBox;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import dev.maxbogomol.paw_paint.gui.window.dock_window.dock_panel.IDockPanel;
import org.gnome.gdk.DragAction;
import org.gnome.glib.GLib;
import org.gnome.gobject.Value;
import org.gnome.gtk.*;

import java.lang.foreign.MemorySegment;
import java.util.*;

public class DockHandler {
    public static double DROP_EDGE = 0.25f;
    public static double DROP_MIN_SIZE = 128f;

    private final MainWindow mainWindow;

    private final Box mainWidgetBox;

    private final Map<MemorySegment, ResizableBox> resizableMap = new HashMap<>();
    private final Map<MemorySegment, SplitBox> splitMap = new HashMap<>();
    private final Set<MemorySegment> watchedWidgets = new HashSet<>();

    private boolean isScheduledCleanup = false;

    public DockHandler(MainWindow mainWindow, Widget centerWidget) {
        this.mainWindow = mainWindow;

        mainWidgetBox = new Box(Orientation.HORIZONTAL, 0);
        mainWidgetBox.setVexpand(true);
        mainWidgetBox.setHexpand(true);

        mainWidgetBox.append(centerWidget);

        setupDrop(centerWidget);
        watchWidget(centerWidget);
    }

    public Box getMainWidgetBox() {
        return mainWidgetBox;
    }

    public void splitWidget(Widget targetWidget, Widget newWidget, PositionType side) {
        Orientation orientation = (side == PositionType.LEFT || side == PositionType.RIGHT) ? Orientation.HORIZONTAL : Orientation.VERTICAL;
        boolean front = (side == PositionType.LEFT || side == PositionType.TOP);

        Widget parent = targetWidget.getParent();
        if (parent instanceof Box parentBox) {
            Widget prevSibling = targetWidget.getPrevSibling();

            ResizableBox resizableBox = new ResizableBox(orientation, !front);
            resizableBox.setChild(newWidget);
            resizableMap.put(resizableBox.handle(), resizableBox);

            SplitBox splitBox = new SplitBox(orientation);
            splitMap.put(splitBox.handle(), splitBox);

            targetWidget.unparent();
            parentBox.insertChildAfter(splitBox, prevSibling);

            if (front) {
                splitBox.append(resizableBox);
                splitBox.append(targetWidget);
            } else {
                splitBox.append(targetWidget);
                splitBox.append(resizableBox);
            }

            watchWidget(newWidget);
            watchWidget(targetWidget);
        }
    }

    private void watchWidget(Widget widget) {
        if (widget == null) return;
        MemorySegment handle = widget.handle();
        if (handle.equals(mainWidgetBox.handle()) || !watchedWidgets.add(handle)) return;

        widget.onNotify("parent", _ -> {
            if (widget.getParent() == null) {
                scheduleCleanup();
            }
        });
    }

    public void scheduleCleanup() {
        if (isScheduledCleanup) return;
        isScheduledCleanup = true;

        GLib.idleAdd(GLib.PRIORITY_DEFAULT_IDLE, () -> {
            isScheduledCleanup = false;
            cleanupTree(mainWidgetBox);
            return false;
        });
    }

    private void cleanupTree(Widget widget) {
        if (widget == null) return;

        Widget child = widget.getFirstChild();
        while (child != null) {
            Widget next = child.getNextSibling();
            cleanupTree(child);
            child = next;
        }

        MemorySegment widgetHandle = widget.handle();

        ResizableBox resizableBox = resizableMap.get(widgetHandle);
        if (resizableBox != null) {
            if (resizableBox.getChild() == null) { //Empty ResizableBox
                resizableMap.remove(widgetHandle);
                resizableBox.unparent();
            }
            return;
        }

        SplitBox splitBox = splitMap.get(widgetHandle);
        if (splitBox != null) {
            Widget firstChild = splitBox.getFirstChild();
            Widget lastChild = splitBox.getLastChild();

            if (firstChild == null) { //Empty SplitBox
                splitMap.remove(widgetHandle);
                splitBox.unparent();
                return;
            } else if (firstChild.handle().equals(lastChild.handle())) { //One child in SplitBox
                Widget grandParent = splitBox.getParent();
                if (grandParent != null) {
                    Widget prevSibling = splitBox.getPrevSibling();
                    firstChild.unparent();
                    splitMap.remove(widgetHandle);
                    splitBox.unparent();

                    if (grandParent instanceof Box grandParentBox) {
                        grandParentBox.insertChildAfter(firstChild, prevSibling);
                    } else {
                        new Box(grandParent.handle()).insertChildAfter(firstChild, prevSibling);
                    }

                    Widget grandGrandParent = grandParent.getParent();
                    if (grandGrandParent != null && resizableMap.containsKey(grandGrandParent.handle())) {
                        ResizableBox innerResizableBox = resizableMap.get(firstChild.handle());
                        if (innerResizableBox != null) {
                            Widget innerWidget = innerResizableBox.getChild();
                            if (innerWidget != null) {
                                innerWidget.unparent();
                                resizableMap.remove(innerResizableBox.handle());
                                innerResizableBox.unparent();
                                new Box(grandParent.handle()).append(innerWidget);
                            }
                        }
                    }

                    cleanupTree(grandParent);
                }
                return;
            }
        }

        boolean isRoot = widgetHandle.equals(mainWidgetBox.handle());
        if (isRoot || splitBox != null) {
            Box box = (Box) widget;
            Orientation orientation = box.getOrientation();
            boolean expandingChild = false;
            ResizableBox unwrapWidget = null;

            for (Widget child1 = box.getFirstChild(); child1 != null; child1 = child1.getNextSibling()) {
                ResizableBox resizableBox1 = resizableMap.get(child1.handle());
                if (resizableBox1 == null || resizableBox1.getOrientation() != orientation) {
                    expandingChild = true;
                    break;
                } else {
                    unwrapWidget = resizableBox1;
                }
            }

            if (!expandingChild && unwrapWidget != null) {
                Widget innerWidget = unwrapWidget.getChild();
                if (innerWidget != null) {
                    Widget prevSibling = unwrapWidget.getPrevSibling();
                    innerWidget.unparent();
                    resizableMap.remove(unwrapWidget.handle());
                    unwrapWidget.unparent();
                    box.insertChildAfter(innerWidget, prevSibling);
                    watchWidget(innerWidget);
                }
            }
        }
    }

    private DockWindow createDockWindow(Widget targetWidget, PositionType side) {
        DockWindow dockWindow = new DockWindow(mainWindow, false);
        Widget dockWindowWidget = dockWindow.getMainWidgetBox();
        setupDrop(dockWindowWidget);
        splitWidget(targetWidget, dockWindowWidget, side);
        return dockWindow;
    }

    private void setupDrop(Widget targetWidget) {
        DropTarget dropTarget = new DropTarget(DockTabButton.getType(), DragAction.MOVE);
        dropTarget.onDrop((value, x, y) -> onTabDrop(value, x, y, targetWidget));
        dropTarget.onMotion((x, y) -> onTabMotion(x, y, targetWidget));
        targetWidget.addController(dropTarget);
    }

    private PositionType getSide(Widget widget, double x, double y) {
        double width = widget.getWidth();
        double height = widget.getHeight();
        if (width <= 0 || height <= 0) return null;

        if (width >= DROP_MIN_SIZE) {
            if (x < width * DROP_EDGE) return PositionType.LEFT;
            if (x > width * (1.0 - DROP_EDGE)) return PositionType.RIGHT;
        }

        if (height >= DROP_MIN_SIZE) {
            if (y < height * DROP_EDGE) return PositionType.TOP;
            if (y > height * (1.0 - DROP_EDGE)) return PositionType.BOTTOM;
        }

        return null;
    }

    private boolean onTabDrop(Value value, double x, double y, Widget targetWidget) {
        if (value != null && value.getObject() instanceof DockTabButton tabButton) {
            PositionType side = getSide(targetWidget, x, y);
            if (side != null) {
                DockWindow dockWindow = tabButton.getDockWindow();
                IDockPanel dockPanel = tabButton.getDockPanel();
                if (dockPanel == null) return false;
                if (dockWindow != null) {
                    if (dockWindow.getMainWidgetBox().handle().equals(targetWidget.handle()) && dockWindow.getDockPanels().size() == 1) return false;
                    if (!dockWindow.getDockPanels().contains(dockPanel)) return false;
                    dockWindow.removeDockPanel(dockPanel);
                }

                DockWindow newWindow = createDockWindow(targetWidget, side);
                newWindow.addDockPanel(dockPanel);

                cleanupTree(mainWidgetBox);
                return true;
            }
        }
        return false;
    }

    private Set<DragAction> onTabMotion(double x, double y, Widget targetWidget) {
        PositionType side = getSide(targetWidget, x, y);
        if (side == null) {
            return Collections.singleton(DragAction.NONE);
        }
        return Collections.singleton(DragAction.MOVE);
    }

    public static class SplitBox extends Box {
        public SplitBox(Orientation orientation) {
            super(orientation, 0);
            setHexpand(true);
            setVexpand(true);
        }
    }
}
