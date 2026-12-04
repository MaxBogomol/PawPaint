package dev.maxbogomol.paw_paint.gui.widget;

import dev.maxbogomol.paw_paint.gui.util.GuiUtil;
import org.gnome.gdk.Cursor;
import org.gnome.gdk.Gdk;
import org.gnome.graphene.Point;
import org.gnome.gtk.*;
import org.javagi.base.Out;

public class ResizableBox extends Box {
    private static final int HANDLE_SIZE = 4;
    private static final int STANDARD_SIZE = 256;

    private final boolean handleFront;

    private final ResizableLayout resizableLayout;
    private final Box handleBox;
    private final Box childBox;

    private int targetSize = 0;
    private int dragStartSize = 0;
    private float dragStartGlobalPosition = 0f;
    private boolean isResizing = false;

    public ResizableBox(Orientation orientation, boolean handleFront) {
        super(orientation, 0);
        this.handleFront = handleFront;

        resizableLayout = new ResizableLayout(orientation);

        Separator firstSeparator = new Separator(GuiUtil.oppositeOrientation(orientation));
        Separator secondSeparator = new Separator(GuiUtil.oppositeOrientation(orientation));

        handleBox = new Box(orientation, HANDLE_SIZE);
        handleBox.addCssClass("background");
        handleBox.append(firstSeparator);
        handleBox.append(secondSeparator);

        childBox = new WidgetBox();
        childBox.setLayoutManager(resizableLayout);
        childBox.setHexpand(true);
        childBox.setVexpand(true);

        if (handleFront) {
            append(handleBox);
            append(childBox);
        } else {
            append(childBox);
            append(handleBox);
        }

        if (orientation == Orientation.HORIZONTAL) {
            handleBox.setCursor(Cursor.fromName("col-resize", null));
            setHexpand(false);
            setVexpand(true);
        } else {
            handleBox.setCursor(Cursor.fromName("row-resize", null));
            setHexpand(true);
            setVexpand(false);
        }

        setTargetSize(STANDARD_SIZE);

        GestureDrag gestureDrag = new GestureDrag();
        gestureDrag.setButton(Gdk.BUTTON_PRIMARY);

        gestureDrag.onDragBegin((startX, startY) -> onHandleDragBegin(gestureDrag, startX, startY));
        gestureDrag.onDragUpdate((offsetX, offsetY) -> onHandleDragUpdate(gestureDrag, offsetX, offsetY));
        gestureDrag.onDragEnd((offsetX, offsetY) -> onHandleDragEnd(gestureDrag, offsetX, offsetY));

        handleBox.addController(gestureDrag);
    }

    public void setChild(Widget child) {
        childBox.append(child);
    }

    public void setTargetSize(int size) {
        this.targetSize = size;
        resizableLayout.layoutChanged();
    }

    public int getTargetSize() {
        return targetSize;
    }

    public Widget getChild() {
        return childBox.getFirstChild();
    }

    private Point localToGlobal(double localX, double localY) {
        Widget root = (Widget) getRoot();
        Point localPoint = new Point((float) localX, (float) localY);
        Point outPoint = new Point();
        if (root != null && handleBox.computePoint(root, localPoint, outPoint)) {
            return outPoint;
        }
        return localPoint;
    }

    private void onHandleDragBegin(GestureDrag gestureDrag, double startX, double startY) {
        if (!isResizing) {
            dragStartSize = (getOrientation() == Orientation.HORIZONTAL) ? childBox.getWidth() : childBox.getHeight();
            Point global = localToGlobal(startX, startY);
            dragStartGlobalPosition = (getOrientation() == Orientation.HORIZONTAL) ? global.readX() : global.readY();
            isResizing = true;
        }
    }

    private void onHandleDragUpdate(GestureDrag gestureDrag, double offsetX, double offsetY) {
        if (isResizing) {
            Out<Double> startX = new Out<>();
            Out<Double> startY = new Out<>();
            gestureDrag.getStartPoint(startX, startY);

            Point global = localToGlobal(startX.get() + offsetX, startY.get() + offsetY);
            float globalPosition = (getOrientation() == Orientation.HORIZONTAL) ? global.readX() : global.readY();

            double delta = globalPosition - dragStartGlobalPosition;
            if (handleFront) delta = -delta;

            setTargetSize((int) Math.round(dragStartSize + delta));
        }
    }

    private void onHandleDragEnd(GestureDrag gestureDrag, double offsetX, double offsetY) {
        isResizing = false;
    }

    public class WidgetBox extends Box {
        public WidgetBox() {
            super(Orientation.HORIZONTAL, 0);
        }
    }

    public class ResizableLayout extends LayoutManager {
        private final Orientation orientation;

        private final Out<Integer> childMinimum = new Out<>();
        private final Out<Integer> childNatural = new Out<>();
        private final Out<Integer> childMinimumBase = new Out<>();
        private final Out<Integer> childNaturalBaseline = new Out<>();

        private ResizableLayout(Orientation orientation) {
            this.orientation = orientation;
        }

        @Override
        public SizeRequestMode getRequestMode(Widget widget) {
            return SizeRequestMode.CONSTANT_SIZE;
        }

        @Override
        public void measure(Widget widget, Orientation orientation, int forSize, Out<Integer> minimum, Out<Integer> natural, Out<Integer> minimumBaseline, Out<Integer> naturalBaseline) {
            int totalMinimum = 0;
            int totalNatural = 0;

            for (Widget child = widget.getFirstChild(); child != null; child = child.getNextSibling()) {
                if (!child.shouldLayout()) continue;
                child.measure(orientation, forSize, childMinimum, childNatural, childMinimumBase, childNaturalBaseline);
                totalMinimum = Math.max(totalMinimum, childMinimum.get());
                totalNatural = Math.max(totalNatural, childNatural.get());
            }

            if (orientation == this.orientation) {
                minimum.set(0);
                natural.set(Math.max(totalMinimum, targetSize));
            } else {
                minimum.set(totalMinimum);
                natural.set(totalNatural);
            }

            minimumBaseline.set(-1);
            naturalBaseline.set(-1);
        }

        @Override
        public void allocate(Widget widget, int width, int height, int baseline) {
            for (Widget child = widget.getFirstChild(); child != null; child = child.getNextSibling()) {
                if (!child.shouldLayout()) continue;
                child.allocate(width, height, baseline, null);
            }
        }
    }
}
