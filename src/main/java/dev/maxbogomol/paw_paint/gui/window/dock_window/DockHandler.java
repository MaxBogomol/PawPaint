package dev.maxbogomol.paw_paint.gui.window.dock_window;

import org.gnome.gtk.*;

public class DockHandler {
    private final Window mainWindow;
    private final Box mainWidgetBox;

    public DockHandler(Window mainWindow, Widget centerWidget) {
        this.mainWindow = mainWindow;

        mainWidgetBox = new Box(Orientation.HORIZONTAL, 0);
        mainWidgetBox.setVexpand(true);
        mainWidgetBox.setHexpand(true);

        mainWidgetBox.append(centerWidget);
    }

    public Box getMainWidgetBox() {
        return mainWidgetBox;
    }

    public void splitWidget(Widget targetWidget, Widget newWidget, PositionType side) {
        Widget parent = targetWidget.getParent();
        if (parent instanceof Box parentBox) {
            Orientation orientation = (side == PositionType.LEFT || side == PositionType.RIGHT) ? Orientation.HORIZONTAL : Orientation.VERTICAL;
            boolean front = (side == PositionType.LEFT || side == PositionType.TOP);

            if (parentBox.getOrientation() == orientation) {
                if (front) {
                    Widget prevSibling = targetWidget.getPrevSibling();
                    parentBox.insertChildAfter(newWidget, prevSibling);
                } else {
                    parentBox.insertChildAfter(newWidget, targetWidget);
                }
            } else {
                Box splitBox = new Box(orientation, 0);

                Widget prevSibling = targetWidget.getPrevSibling();
                targetWidget.unparent();
                parentBox.insertChildAfter(splitBox, prevSibling);

                if (front) {
                    splitBox.append(newWidget);
                    splitBox.append(targetWidget);
                } else {
                    splitBox.append(targetWidget);
                    splitBox.append(newWidget);
                }
            }
        }
    }
}
