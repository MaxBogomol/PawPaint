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

    public DockHandler(MainWindow mainWindow, Widget centerWidget) {
        this.mainWindow = mainWindow;

        mainWidgetBox = new Box(Orientation.HORIZONTAL, 0);
        mainWidgetBox.setVexpand(true);
        mainWidgetBox.setHexpand(true);

        mainWidgetBox.append(centerWidget);

        setupDrop(centerWidget);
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
        }
    }

    public void cleanupTree() {
        cleanupNode(mainWidgetBox);
    }

    private Widget cleanupNode(Widget node) {
        if (node == null) return null;

        MemorySegment handle = node.handle();

        ResizableBox resizableBox = resizableMap.get(handle);
        if (resizableBox != null) {
            Widget oldChild = resizableBox.getChild();
            Widget newChild = cleanupNode(oldChild);

            if (newChild == null) { //Remove child
                resizableMap.remove(handle);
                resizableBox.unparent();
                return null;
            }

            ResizableBox innerResizableBox = resizableMap.get(newChild.handle());
            if (innerResizableBox != null) { //If ResizableBox attachment
                Widget innerWidget = innerResizableBox.getChild();
                if (innerWidget != null) innerWidget.unparent();
                resizableMap.remove(innerResizableBox.handle());
                innerResizableBox.unparent();
                newChild = innerWidget;

                if (newChild == null) { //Remove child
                    resizableMap.remove(handle);
                    resizableBox.unparent();
                    return null;
                }
            }

            if (!oldChild.handle().equals(newChild.handle())) {
                resizableBox.setChild(newChild); //Repackaging children
            }

            return resizableBox;
        }

        SplitBox splitBox = splitMap.get(handle);
        boolean isRoot = handle.equals(mainWidgetBox.handle());

        if (splitBox != null || isRoot) {
            Box box = (Box) node;
            List<Widget> children = new ArrayList<>();

            Widget child = box.getFirstChild();
            while (child != null) { //Wash the children
                Widget next = child.getNextSibling();
                Widget cleanedChild = cleanupNode(child);
                if (cleanedChild != null) children.add(cleanedChild);
                child = next;
            }

            cleanBox(box, children); //Fix Box

            if (splitBox != null) {
                if (children.isEmpty()) { //Empty SplitBox
                    splitMap.remove(handle);
                    splitBox.unparent();
                    return null;
                }
                if (children.size() == 1) { //Single child in SplitBox
                    Widget singleChild = children.getFirst();
                    singleChild.unparent();
                    splitMap.remove(handle);
                    splitBox.unparent();

                    ResizableBox innerResizableBox = resizableMap.get(singleChild.handle());
                    if (innerResizableBox != null && innerResizableBox.getChild() != null) { //If ResizableBox attachment
                        Widget innerWidget = innerResizableBox.getChild();
                        innerWidget.unparent();
                        resizableMap.remove(innerResizableBox.handle());
                        innerResizableBox.unparent();
                        return cleanupNode(innerWidget);
                    }

                    return cleanupNode(singleChild);
                }
            }

            cleanResizableBox(box); //Fix ResizableBox
        }

        return node;
    }

    private void cleanBox(Box box, List<Widget> children) {
        Widget current = box.getFirstChild();
        while (current != null) {
            Widget next = current.getNextSibling();
            current.unparent();
            current = next;
        }
        for (Widget child : children) {
            box.append(child);
        }
    }

    private void cleanResizableBox(Box box) {
        Orientation orientation = box.getOrientation();
        ResizableBox unwrapWidget = null;

        for (Widget child = box.getFirstChild(); child != null; child = child.getNextSibling()) {
            ResizableBox resizableBox = resizableMap.get(child.handle());
            if (resizableBox == null || resizableBox.getOrientation() != orientation) return;
            unwrapWidget = resizableBox;
        }

        if (unwrapWidget != null && unwrapWidget.getChild() != null) {
            Widget innerWidget = unwrapWidget.getChild();
            Widget previousWidget = unwrapWidget.getPrevSibling();

            innerWidget.unparent();
            resizableMap.remove(unwrapWidget.handle());
            unwrapWidget.unparent();

            box.insertChildAfter(innerWidget, previousWidget);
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

                    GLib.idleAdd(GLib.PRIORITY_DEFAULT, () -> {
                        dockWindow.removeDockPanel(dockPanel);
                        DockWindow newWindow = createDockWindow(targetWidget, side);
                        newWindow.addDockPanel(dockPanel);
                        return false;
                    });
                    return true;
                }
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
