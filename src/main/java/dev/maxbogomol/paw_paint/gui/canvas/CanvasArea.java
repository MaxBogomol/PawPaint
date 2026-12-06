package dev.maxbogomol.paw_paint.gui.canvas;

import dev.maxbogomol.paw_paint.core.canvas.Canvas;
import dev.maxbogomol.paw_paint.core.color.Color;
import dev.maxbogomol.paw_paint.core.color.Colors;
import org.freedesktop.cairo.*;
import org.freedesktop.cairo.Filter;
import org.gnome.gdk.Gdk;
import org.gnome.gdk.ModifierType;
import org.gnome.gtk.*;
import org.javagi.base.Out;

import java.io.IOException;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.Set;

public class CanvasArea {
    private static final int IMAGE_TILE_SIZE = (int) Math.pow(2, 15);
    private static final int BACKGROUND_PATTERN_CELL_SIZE = 32;
    private static final double PIXEL_GRID_ZOOM = 16.0f;
    private static final double BOLD_PIXEL_GRID_FACTOR = 5f;

    public static final double MIN_ZOOM = 0.01f;
    public static final double MAX_ZOOM = 256.0f;
    private static final double MIN_ZOOM_CLAMP_OFFSET = 128.0f;
    private static final double ZOOM_CLAMP_SCALE = 0.1f;
    private static final double ROTATION_ANGLE_LOCK = Math.toRadians(15.0f);
    private static final double MOUSE_SCROLL_ANGLE_STEP = Math.toRadians(5.0f);
    private static final double TOUCH_ROTATION_SNAP_THRESHOLD = Math.toRadians(1.5f);

    private final Canvas canvas;

    private final Box mainWidgetBox;

    private final DrawingArea drawingArea;

    private ImageSurface imageSurface;
    private SurfacePattern backgroundPattern;

    private byte[] pixelData;
    private Color color = Color.create();

    private double canvasOffsetX = 0;
    private double canvasOffsetY = 0;
    private double canvasZoom = 1f;
    private double canvasRotation = 0;
    private boolean canvasFlipHorizontal = false;
    private boolean canvasFlipVertical = false;

    private boolean showAll = false;
    private boolean showBackground = true;

    private boolean touchRotationSnap = true;

    private boolean showTiles = false;
    private int tileStepX = 1;
    private int tileStepY = 1;

    private boolean showGrid = false;
    private int gridStepX = 1;
    private int gridStepY = 1;
    private boolean boldGridLines = false;

    private boolean showAnchorPoints = true;
    private boolean showDragMovingAnchorPoints = true;
    private boolean showDragRotatingAnchorPoints = true;
    private boolean showTouchAnchorPoints = true;

    private double dragX = 0;
    private double dragY = 0;
    private double dragStartX = 0;
    private double dragStartY = 0;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;
    private double dragStartAngle = 0;
    private double dragRotation = 0;
    private boolean isDragMoving = false;
    private boolean isDragRotating = false;

    private double touchX = 0;
    private double touchY = 0;
    private double touchStartX = 0;
    private double touchStartY = 0;
    private double touchOffsetX = 0;
    private double touchOffsetY = 0;
    private double touchZoom = 0;
    private double touchRotation = 0;
    private boolean isTouchMoving = false;

    public CanvasArea(Canvas canvas) {
        this.canvas = canvas;
        this.pixelData = canvas.getColorFormat().createPixelData();

        drawingArea = new DrawingArea();
        drawingArea.setHexpand(true);
        drawingArea.setVexpand(true);

        drawingArea.setDrawFunc(this::setDrawingAreaDrawFunction);

        drawingArea.onResize(this::onResize);

        GestureDrag gestureDrag = new GestureDrag();
        gestureDrag.setButton(Gdk.BUTTON_MIDDLE);
        gestureDrag.setExclusive(true);
        gestureDrag.onDragBegin((startX, startY) -> onCanvasDragBegin(gestureDrag, startX, startY));
        gestureDrag.onDragUpdate((offsetX, offsetY) -> onCanvasDragUpdate(gestureDrag, offsetX, offsetY));
        gestureDrag.onDragEnd((offsetX, offsetY) -> onCanvasDragEnd(gestureDrag, offsetX, offsetY));

        EventControllerMotion motionController = new EventControllerMotion();
        motionController.onMotion((x, y) -> onCanvasMotion(motionController, x, y));

        EventControllerScroll scrollController = new EventControllerScroll(EventControllerScrollFlags.VERTICAL);
        scrollController.onScroll((dx, dy) -> onCanvasScroll(scrollController, dx, dy));

        GestureZoom gestureZoom = new GestureZoom();
        gestureZoom.onBegin(sequence -> onCanvasTouchBegin(gestureZoom));
        gestureZoom.onEnd(sequence -> onCanvasTouchEnd(gestureZoom));
        gestureZoom.onScaleChanged(scale -> onCanvasTouchUpdate(gestureZoom, scale, 0.0f, true));

        GestureRotate gestureRotate = new GestureRotate();
        gestureRotate.onBegin(sequence -> onCanvasTouchBegin(gestureRotate));
        gestureRotate.onEnd(sequence -> onCanvasTouchEnd(gestureZoom));
        gestureRotate.onAngleChanged((angle, angleDelta) -> onCanvasTouchUpdate(gestureRotate, 1.0f, angleDelta, false));

        gestureZoom.group(gestureRotate);

        drawingArea.addController(gestureDrag);
        drawingArea.addController(motionController);
        drawingArea.addController(scrollController);
        drawingArea.addController(gestureZoom);
        drawingArea.addController(gestureRotate);

        mainWidgetBox = new Box(Orientation.VERTICAL, 0);
        mainWidgetBox.append(drawingArea);

        createImageSurface();
        createBackgroundPattern();

        blendSurface();
    }

    private void createImageSurface() {
        boolean intSurface = canvas.getColorFormat().getBitDepth() <= 8;
        imageSurface = ImageSurface.create(intSurface ? Format.ARGB32 : Format.RGBA128F, canvas.getWidth(), canvas.getHeight());
    }

    private void createBackgroundPattern() {
        int cellSize = BACKGROUND_PATTERN_CELL_SIZE;
        int patternSize = cellSize * 2;

        ImageSurface patternSurface = ImageSurface.create(Format.RGB24, patternSize, patternSize);
        Context cr = null;
        try {
            cr = Context.create(patternSurface);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        cr.setSourceRGB(Colors.WHITE.getRed(), Colors.WHITE.getGreen(), Colors.WHITE.getBlue());
        cr.rectangle(0, 0, cellSize, cellSize);
        cr.rectangle(cellSize, cellSize, cellSize, cellSize);
        cr.fill();

        cr.setSourceRGB(Colors.LIGHT_GRAY.getRed(), Colors.LIGHT_GRAY.getGreen(), Colors.LIGHT_GRAY.getBlue());
        cr.rectangle(cellSize, 0, cellSize, cellSize);
        cr.rectangle(0, cellSize, cellSize, cellSize);
        cr.fill();

        backgroundPattern = SurfacePattern.create(patternSurface);
        backgroundPattern.setExtend(Extend.REPEAT);
        backgroundPattern.setFilter(Filter.NEAREST);
    }

    public Box getMainWidgetBox() {
        return mainWidgetBox;
    }

    private void blendSurface() {
        boolean intSurface = canvas.getColorFormat().getBitDepth() <= 8;

        imageSurface.flush();

        MemorySegment data = imageSurface.getData();
        int stride = imageSurface.getStride();
        int channelValue = 255;

        for (int y = 0; y < canvas.getHeight(); y++) {
            for (int x = 0; x < canvas.getWidth(); x++) {
                canvas.getMainLayerGroup().getPixel(x, y, color, pixelData);

                float red = color.r;
                float green = color.g;
                float blue = color.b;
                float alpha = color.a;

                if (intSurface) {
                    int argb = 0;

                    if (alpha > 0) {
                        float mult = alpha * channelValue;
                        int r = (int) (red * mult);
                        int g = (int) (green * mult);
                        int b = (int) (blue * mult);
                        int a = (int) (mult);

                        argb = (a << 24) | (r << 16) | (g << 8) | b;
                    }

                    long pixelOffset = (long) y * stride + x * 4L;
                    data.set(ValueLayout.JAVA_INT, pixelOffset, argb);
                } else {
                    if (alpha > 0) {
                        red = red * alpha;
                        green = green * alpha;
                        blue = blue * alpha;
                    } else {
                        red = green = blue = alpha = 0;
                    }

                    long pixelOffset = (long) y * stride + x * 16L;
                    data.set(ValueLayout.JAVA_FLOAT, pixelOffset, red);
                    data.set(ValueLayout.JAVA_FLOAT, pixelOffset + 4, green);
                    data.set(ValueLayout.JAVA_FLOAT, pixelOffset + 8, blue);
                    data.set(ValueLayout.JAVA_FLOAT, pixelOffset + 12, alpha);
                }
            }
        }
        imageSurface.markDirty();
    }

    private void clampCanvasOffset() {
        double baseMaxOffsetX = Math.max(0.0f, (drawingArea.getWidth() / 2.0f) - Math.min(drawingArea.getWidth() * ZOOM_CLAMP_SCALE, MIN_ZOOM_CLAMP_OFFSET));
        double baseMaxOffsetY = Math.max(0.0f, (drawingArea.getHeight() / 2.0f) - Math.min(drawingArea.getHeight() * ZOOM_CLAMP_SCALE, MIN_ZOOM_CLAMP_OFFSET));

        double zoomScale = canvasZoom / MIN_ZOOM;
        double maxOffsetX = baseMaxOffsetX * zoomScale;
        double maxOffsetY = baseMaxOffsetY * zoomScale;

        canvasOffsetX = Math.clamp(canvasOffsetX, -maxOffsetX, maxOffsetX);
        canvasOffsetY = Math.clamp(canvasOffsetY, -maxOffsetY, maxOffsetY);
    }

    private double canvasRotationSnap(double angle, double threshold) {
        double nearestLock = Math.round(angle / ROTATION_ANGLE_LOCK) * ROTATION_ANGLE_LOCK;
        if (Math.abs(angle - nearestLock) <= threshold) {
            return nearestLock;
        }
        return angle;
    }

    private void updateDrawingArea() {
        drawingArea.queueDraw();
    }

    private void drawImage(Context cr) {
        cr.save();
        cr.setSource(imageSurface, 0, 0);
        cr.getSource().setFilter(Filter.NEAREST);
        cr.paint();
        cr.restore();
    }

    private void drawBackground(Context cr, int tileStepX, int tileStepY, boolean showAll) {
        cr.save();
        if (!showAll) {
            cr.translate(-canvas.getWidth() * tileStepX, -canvas.getHeight() * tileStepY);
            cr.rectangle(0, 0, canvas.getWidth() * (tileStepX * 2 + 1), canvas.getHeight() * (tileStepY * 2 + 1));
            cr.clip();
        }
        cr.identityMatrix();
        cr.setSource(backgroundPattern);
        cr.paint();
        cr.restore();
    }

    private void drawPixelGrid(Context cr, int width, int height, int gridStepX, int gridStepY, int tileStepX, int tileStepY, boolean clip) {
        Point p1 = cr.deviceToUser(new Point(0, 0));
        Point p2 = cr.deviceToUser(new Point(width, 0));
        Point p3 = cr.deviceToUser(new Point(0, height));
        Point p4 = cr.deviceToUser(new Point(width, height));

        double minX = Math.min(Math.min(p1.x(), p2.x()), Math.min(p3.x(), p4.x()));
        double minY = Math.min(Math.min(p1.y(), p2.y()), Math.min(p3.y(), p4.y()));
        double maxX = Math.max(Math.max(p1.x(), p2.x()), Math.max(p3.x(), p4.x()));
        double maxY = Math.max(Math.max(p1.y(), p2.y()), Math.max(p3.y(), p4.y()));

        if (clip) {
            minX = Math.max(-canvas.getWidth() * tileStepX, minX);
            minY = Math.max(-canvas.getHeight() * tileStepY, minY);
            maxX = Math.min(canvas.getWidth() * (tileStepX + 1), maxX);
            maxY = Math.min(canvas.getHeight() * (tileStepY + 1), maxY);
        }

        int startX = Math.floorDiv((int) Math.floor(minX), gridStepX) * gridStepX;
        int startY = Math.floorDiv((int) Math.floor(minY), gridStepY) * gridStepY;
        int endX = (int) Math.ceil(maxX);
        int endY = (int) Math.ceil(maxY);

        if (startX < endX && startY < endY) {
            double threshold = PIXEL_GRID_ZOOM / Math.max(gridStepX, gridStepY);
            double alpha = Math.min(0.5f, (canvasZoom - threshold) / (threshold * 2.0f) * 0.5f);

            cr.save();
            cr.setLineWidth(1.0f / canvasZoom * (boldGridLines ? BOLD_PIXEL_GRID_FACTOR : 1.0f));
            cr.setOperator(Operator.DIFFERENCE);
            cr.setSourceRGBA(Colors.GRAY.getRed(), Colors.GRAY.getGreen(), Colors.GRAY.getBlue(), alpha);

            for (int x = startX; x <= endX; x += gridStepX) {
                cr.moveTo(x, startY);
                cr.lineTo(x, endY);
            }
            for (int y = startY; y <= endY; y += gridStepY) {
                cr.moveTo(startX, y);
                cr.lineTo(endX, y);
            }

            cr.stroke();
            cr.restore();
        }
    }

    private void drawDragAnchorPoints(Context cr, double centerX, double centerY, boolean center) {
        cr.save();
        cr.identityMatrix();

        cr.setLineWidth(2f);
        cr.setOperator(Operator.DIFFERENCE);

        if (center) {
            cr.setSourceRGBA(Colors.GRAY.getRed(), Colors.GRAY.getGreen(), Colors.GRAY.getBlue(), 0.5f);
            cr.arc(centerX, centerY, 8f, 0, Math.PI * 2f);
            cr.fillPreserve();
            cr.stroke();
        }

        cr.setSourceRGBA(Colors.LIGHT_GRAY.getRed(), Colors.LIGHT_GRAY.getGreen(), Colors.LIGHT_GRAY.getBlue(), 0.5f);
        cr.arc(dragStartX, dragStartY, 6f, 0, Math.PI * 2f);
        cr.fillPreserve();
        cr.stroke();

        cr.setSourceRGBA(Colors.LIGHT_GRAY.getRed(), Colors.LIGHT_GRAY.getGreen(), Colors.LIGHT_GRAY.getBlue(), 0.5f);
        cr.arc(dragX, dragY, 6f, 0, Math.PI * 2f);
        cr.stroke();

        cr.restore();
    }

    private void drawTouchAnchorPoints(Context cr) {
        cr.save();
        cr.identityMatrix();

        cr.setLineWidth(2f);
        cr.setOperator(Operator.DIFFERENCE);

        cr.setSourceRGBA(Colors.LIGHT_GRAY.getRed(), Colors.LIGHT_GRAY.getGreen(), Colors.LIGHT_GRAY.getBlue(), 0.5f);
        cr.arc(touchStartX, touchStartY, 6f, 0, Math.PI * 2f);
        cr.fillPreserve();
        cr.stroke();

        cr.setSourceRGBA(Colors.LIGHT_GRAY.getRed(), Colors.LIGHT_GRAY.getGreen(), Colors.LIGHT_GRAY.getBlue(), 0.5f);
        cr.arc(touchX, touchY, 6f * (canvasZoom / touchZoom), 0, Math.PI * 2f);
        cr.stroke();

        cr.restore();
    }

    private void setDrawingAreaDrawFunction(DrawingArea drawingArea, Context cr, int width, int height) {
        int tileStepX = showTiles ? this.tileStepX : 0;
        int tileStepY = showTiles ? this.tileStepY : 0;

        double centerX = width / 2.0f;
        double centerY = height / 2.0f;

        cr.translate(centerX + canvasOffsetX, centerY + canvasOffsetY);
        cr.rotate(canvasRotation);
        cr.scale(canvasZoom, canvasZoom);
        cr.scale(canvasFlipHorizontal ? -1.0f : 1.0f, canvasFlipVertical ? -1.0f : 1.0f);
        cr.translate(-canvas.getWidth() / 2.0f, -canvas.getHeight() / 2.0f);

        if (showBackground) drawBackground(cr, tileStepX, tileStepY, showAll);

        for (int y = -tileStepY; y <= tileStepY; y++) {
            for (int x = -tileStepX; x <= tileStepX; x++) {
                cr.save();
                cr.translate(canvas.getWidth() * x, canvas.getHeight() * y);
                drawImage(cr);
                cr.restore();
            }
        }

        if (showGrid && canvasZoom >= PIXEL_GRID_ZOOM / Math.max(gridStepX, gridStepY)) {
            drawPixelGrid(cr, width, height, gridStepX, gridStepY, tileStepX, tileStepY, !showAll);
        }

        if (showAnchorPoints) {
            if (showDragMovingAnchorPoints && isDragMoving) drawDragAnchorPoints(cr, 0, 0, false);
            if (showDragRotatingAnchorPoints && isDragRotating) drawDragAnchorPoints(cr, centerX, centerY, true);
            if (showTouchAnchorPoints && isTouchMoving) drawTouchAnchorPoints(cr);
        }
    }

    private void onResize(int width, int height) {
        clampCanvasOffset();
    }

    private void onCanvasDragBegin(GestureDrag gestureDrag, double startX, double startY) {
        dragStartX = startX;
        dragStartY = startY;
        dragOffsetX = canvasOffsetX;
        dragOffsetY = canvasOffsetY;

        Set<ModifierType> modifiers = gestureDrag.getCurrentEventState();
        if (modifiers.contains(ModifierType.SHIFT_MASK)) {
            double centerX = drawingArea.getWidth() / 2.0f;
            double centerY = drawingArea.getHeight() / 2.0f;
            dragStartAngle = Math.atan2(startY - centerY, startX - centerX);
            dragRotation = canvasRotation;
            isDragRotating = true;
            updateDrawingArea();
        }
    }

    private void onCanvasDragUpdate(GestureDrag gestureDrag, double offsetX, double offsetY) {
        isDragMoving = false;

        if (isDragRotating) {
            Set<ModifierType> modifiers = gestureDrag.getCurrentEventState();
            boolean lockRotation = modifiers.contains(ModifierType.CONTROL_MASK);
            boolean centerPivot = modifiers.contains(ModifierType.ALT_MASK);

            double centerX = drawingArea.getWidth() / 2.0f;
            double centerY = drawingArea.getHeight() / 2.0f;
            double currentX = dragStartX + offsetX;
            double currentY = dragStartY + offsetY;

            double currentAngle = Math.atan2(currentY - centerY, currentX - centerX);
            double newRotation = dragRotation + (currentAngle - dragStartAngle);
            if (lockRotation) newRotation = Math.round(newRotation / ROTATION_ANGLE_LOCK) * ROTATION_ANGLE_LOCK;

            double deltaAngle = newRotation - dragRotation;

            double pivotX = centerPivot ? centerX : dragStartX;
            double pivotY = centerPivot ? centerY : dragStartY;
            double canvasCenterX = centerX + dragOffsetX;
            double canvasCenterY = centerY + dragOffsetY;
            double relativeX = canvasCenterX - pivotX;
            double relativeY = canvasCenterY - pivotY;

            double rotatedCenterX = pivotX + (relativeX * Math.cos(deltaAngle) - relativeY * Math.sin(deltaAngle));
            double rotatedCenterY = pivotY + (relativeX * Math.sin(deltaAngle) + relativeY * Math.cos(deltaAngle));

            canvasOffsetX = rotatedCenterX - centerX;
            canvasOffsetY = rotatedCenterY - centerY;
            clampCanvasOffset();

            canvasRotation = newRotation;
        } else {
            canvasOffsetX = dragOffsetX + offsetX;
            canvasOffsetY = dragOffsetY + offsetY;
            clampCanvasOffset();
            isDragMoving = true;
        }
        updateDrawingArea();
    }

    private void onCanvasDragEnd(GestureDrag gestureDrag, double offsetX, double offsetY) {
        isDragMoving = false;
        isDragRotating = false;
        updateDrawingArea();
    }

    private void onCanvasMotion(EventControllerMotion motionController, double x, double y) {
        dragX = x;
        dragY = y;
    }

    private boolean onCanvasScroll(EventControllerScroll scrollController, double dx, double dy) {
        Set<ModifierType> modifiers = scrollController.getCurrentEventState();
        if (!isDragMoving && !isDragRotating) {
            double centerX = drawingArea.getWidth() / 2.0f;
            double centerY = drawingArea.getHeight() / 2.0f;

            boolean centerPivot = modifiers.contains(ModifierType.ALT_MASK);

            if (modifiers.contains(ModifierType.SHIFT_MASK)) {
                boolean lockRotation = modifiers.contains(ModifierType.CONTROL_MASK);

                double deltaAngle = (lockRotation ? ROTATION_ANGLE_LOCK : MOUSE_SCROLL_ANGLE_STEP) * dy;

                double pivotX = centerPivot ? centerX : dragX;
                double pivotY = centerPivot ? centerY : dragY;
                double relativeX = pivotX - (centerX + canvasOffsetX);
                double relativeY = pivotY - (centerY + canvasOffsetY);

                canvasOffsetX += relativeX - (relativeX * Math.cos(deltaAngle) - relativeY * Math.sin(deltaAngle));
                canvasOffsetY += relativeY - (relativeX * Math.sin(deltaAngle) + relativeY * Math.cos(deltaAngle));
                clampCanvasOffset();

                canvasRotation += deltaAngle;
                if (lockRotation) canvasRotation = Math.round(canvasRotation / ROTATION_ANGLE_LOCK) * ROTATION_ANGLE_LOCK;
            } else {
                double zoomFactor = Math.pow(1.1f, -dy);
                double newZoom = Math.clamp(canvasZoom * zoomFactor, MIN_ZOOM, MAX_ZOOM);

                if (newZoom != canvasZoom) {
                    double scaleRatio = newZoom / canvasZoom;

                    double pivotX = centerPivot ? centerX : dragX;
                    double pivotY = centerPivot ? centerY : dragY;
                    double relativeX = pivotX - (centerX + canvasOffsetX);
                    double relativeY = pivotY - (centerY + canvasOffsetY);

                    canvasOffsetX -= relativeX * (scaleRatio - 1.0f);
                    canvasOffsetY -= relativeY * (scaleRatio - 1.0f);

                    canvasZoom = newZoom;

                    clampCanvasOffset();
                }
            }
            updateDrawingArea();
        }
        return true;
    }

    private void onCanvasTouchBegin(Gesture gesture) {
        if (!isTouchMoving) {
            Out<Double> bx = new Out<>();
            Out<Double> by = new Out<>();
            gesture.getBoundingBoxCenter(bx, by);
            touchX = bx.get();
            touchY = by.get();
            touchStartX = bx.get();
            touchStartY = by.get();
            touchOffsetX = canvasOffsetX;
            touchOffsetY = canvasOffsetY;
            touchZoom = canvasZoom;
            touchRotation = canvasRotation;
            isTouchMoving = true;
            updateDrawingArea();
        }
    }

    private void onCanvasTouchUpdate(Gesture gesture, double scale, double angleDelta, boolean isZoom) {
        double centerX = drawingArea.getWidth() / 2.0f;
        double centerY = drawingArea.getHeight() / 2.0f;

        Out<Double> bx = new Out<>();
        Out<Double> by = new Out<>();
        gesture.getBoundingBoxCenter(bx, by);
        touchX = bx.get();
        touchY = by.get();

        if (isZoom) {
            canvasZoom = Math.clamp(touchZoom * scale, MIN_ZOOM, MAX_ZOOM);
        } else {
            canvasRotation = touchRotation + angleDelta;
            if (touchRotationSnap) canvasRotation = canvasRotationSnap(canvasRotation, TOUCH_ROTATION_SNAP_THRESHOLD);
        }

        double newScale = canvasZoom / touchZoom;
        double newAngle = canvasRotation - touchRotation;
        double relativeX = centerX + touchOffsetX - touchStartX;
        double relativeY = centerY + touchOffsetY - touchStartY;
        double newRelativeX = (relativeX * Math.cos(newAngle) - relativeY * Math.sin(newAngle)) * newScale;
        double newRelativeY = (relativeX * Math.sin(newAngle) + relativeY * Math.cos(newAngle)) * newScale;

        canvasOffsetX = touchX + newRelativeX - centerX;
        canvasOffsetY = touchY + newRelativeY - centerY;

        clampCanvasOffset();
        updateDrawingArea();
    }

    private void onCanvasTouchEnd(Gesture gesture) {
        isTouchMoving = false;
        updateDrawingArea();
    }

    public double getCanvasOffsetX() {
        return canvasOffsetX;
    }

    public double getCanvasOffsetY() {
        return canvasOffsetY;
    }

    public double getZoom() {
        return canvasZoom;
    }

    public double getRotation() {
        return canvasRotation;
    }

    public int getTileStepX() {
        return tileStepX;
    }

    public int getTileStepY() {
        return tileStepY;
    }

    public int getGridStepX() {
        return gridStepX;
    }

    public int getGridStepY() {
        return gridStepY;
    }

    public void resetView() {
        resetPosition();
        resetZoom();
        resetRotation();
        resetFlip();
        setShowTiles(false);
        updateDrawingArea();
    }

    public void resetPosition() {
        canvasOffsetX = 0.0f;
        canvasOffsetY = 0.0f;
        updateDrawingArea();
    }

    public void setPosition(double x, double y) {
        this.canvasOffsetX = x;
        this.canvasOffsetY = y;
        clampCanvasOffset();
        updateDrawingArea();
    }

    public void resetZoom() {
        canvasZoom = 1.0f;
        updateDrawingArea();
    }

    public void setZoom(double zoom) {
        canvasZoom = Math.clamp(zoom, MIN_ZOOM, MAX_ZOOM);
        clampCanvasOffset();
        updateDrawingArea();
    }

    public void zoomIn() {
        setZoom(canvasZoom * 1.25f);
    }

    public void zoomOut() {
        setZoom(canvasZoom / 1.25f);
    }

    public void fitCanvasToWindow() {
        double width = drawingArea.getWidth();
        double height = drawingArea.getHeight();
        if (width > 0 && height > 0) {
            double rotatedWidth = canvas.getWidth() * Math.abs(Math.cos(canvasRotation)) + canvas.getHeight() * Math.abs(Math.sin(canvasRotation));
            double rotatedHeight = canvas.getWidth() * Math.abs(Math.sin(canvasRotation)) + canvas.getHeight() * Math.abs(Math.cos(canvasRotation));
            double scaleX = width / rotatedWidth;
            double scaleY = height / rotatedHeight;
            canvasZoom = Math.clamp(Math.min(scaleX, scaleY), MIN_ZOOM, MAX_ZOOM);
        }
        resetPosition();
    }

    public void fitCanvasToWindowWidth() {
        double width = drawingArea.getWidth();
        double height = drawingArea.getHeight();
        if (width > 0 && height > 0) {
            double rotatedWidth = canvas.getWidth() * Math.abs(Math.cos(canvasRotation)) + canvas.getHeight() * Math.abs(Math.sin(canvasRotation));
            double scaleX = width / rotatedWidth;
            canvasZoom = Math.clamp(scaleX, MIN_ZOOM, MAX_ZOOM);
        }
        resetPosition();
    }

    public void fitCanvasToWindowHeight() {
        double width = drawingArea.getWidth();
        double height = drawingArea.getHeight();
        if (width > 0 && height > 0) {
            double rotatedHeight = canvas.getWidth() * Math.abs(Math.sin(canvasRotation)) + canvas.getHeight() * Math.abs(Math.cos(canvasRotation));
            double scaleY = height / rotatedHeight;
            canvasZoom = Math.clamp(scaleY, MIN_ZOOM, MAX_ZOOM);
        }
        resetPosition();
    }

    public void resetRotation() {
        canvasRotation = 0.0f;
        updateDrawingArea();
    }

    public void setRotation(double angle) {
        canvasRotation = angle;
        clampCanvasOffset();
        updateDrawingArea();
    }

    public void rotateBy(double angle) {
        setRotation(canvasRotation + angle);
    }

    public void setTouchRotationSnap(boolean snap) {
        this.touchRotationSnap = snap;
    }

    public void resetFlip() {
        canvasFlipHorizontal = false;
        canvasFlipVertical = false;
        updateDrawingArea();
    }

    public void setFlipHorizontal(boolean flipHorizontal) {
        this.canvasFlipHorizontal = flipHorizontal;
        updateDrawingArea();
    }

    public void setFlipVertical(boolean flipVertical) {
        this.canvasFlipVertical = flipVertical;
        updateDrawingArea();
    }

    public void setShowAll(boolean show) {
        this.showAll = show;
        updateDrawingArea();
    }

    public void setShowBackground(boolean show) {
        this.showBackground = show;
        updateDrawingArea();
    }

    public void setShowTiles(boolean show) {
        this.showTiles = show;
        updateDrawingArea();
    }

    public void setTileSteps(int stepX, int stepY) {
        this.tileStepX = Math.max(0, stepX);
        this.tileStepY = Math.max(0, stepY);
        updateDrawingArea();
    }

    public void setShowGrid(boolean show) {
        this.showGrid = show;
        updateDrawingArea();
    }

    public void setGridSteps(int stepX, int stepY) {
        this.gridStepX = Math.max(1, stepX);
        this.gridStepY = Math.max(1, stepY);
        updateDrawingArea();
    }

    public void setBoldGridLines(boolean bold) {
        this.boldGridLines = bold;
        updateDrawingArea();
    }

    public void setShowAnchorPoints(boolean show) {
        this.showAnchorPoints = show;
        updateDrawingArea();
    }

    public void setShowDragMovingAnchorPoints(boolean show) {
        this.showDragMovingAnchorPoints = show;
        updateDrawingArea();
    }

    public void setShowDragRotatingAnchorPoints(boolean show) {
        this.showDragRotatingAnchorPoints = show;
        updateDrawingArea();
    }

    public void setShowTouchAnchorPoints(boolean show) {
        this.showTouchAnchorPoints = show;
        updateDrawingArea();
    }
}
