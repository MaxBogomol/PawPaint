package dev.maxbogomol.paw_paint.gui.window;

import dev.maxbogomol.paw_paint.PawPaint;
import dev.maxbogomol.paw_paint.core.canvas.Canvas;
import dev.maxbogomol.paw_paint.core.canvas.layer.Layer;
import dev.maxbogomol.paw_paint.core.canvas.layer.LayerGroup;
import dev.maxbogomol.paw_paint.core.color.Color;
import dev.maxbogomol.paw_paint.core.color.blend.BlendModes;
import dev.maxbogomol.paw_paint.core.color.compose.ComposeModes;
import dev.maxbogomol.paw_paint.core.color.format.ColorFormat;
import dev.maxbogomol.paw_paint.core.color.format.ColorFormats;
import dev.maxbogomol.paw_paint.gui.action.MainWindowViewActions;
import dev.maxbogomol.paw_paint.gui.canvas.CanvasArea;
import dev.maxbogomol.paw_paint.gui.menu.MainWindowMenu;
import dev.maxbogomol.paw_paint.gui.window.dock_window.DockHandler;
import dev.maxbogomol.paw_paint.gui.window.dock_window.DockWindow;
import dev.maxbogomol.paw_paint.gui.window.dock_window.dock_panel.LayersDockPanel;
import dev.maxbogomol.paw_paint.gui.window.dock_window.dock_panel.SimpleDockPanel;
import org.gnome.gtk.*;
import org.gnome.pango.EllipsizeMode;

public class MainWindow {
    private static final int STANDARD_WINDOW_WIDTH = 1024;
    private static final int STANDARD_WINDOW_HEIGHT = 768;
    private static final int MIN_WINDOW_WIDTH = 256;
    private static final int MIN_WINDOW_HEIGHT = 192;

    private final Application application;

    private final ApplicationWindow applicationWindow;
    private final Label titleLabel;
    private final HeaderBar headerBar;

    private final Box mainBox;
    private final Box menuHeaderBox;
    private final Box menuBox;

    private MainWindowMenu mainWindowMenu;
    private CanvasArea canvasArea;

    private final MainWindowViewActions mainWindowViewActions;

    public MainWindow(Application application) {
        this.application = application;

        applicationWindow = new ApplicationWindow(application);
        applicationWindow.setTitle(PawPaint.APPLICATION_NAME);
        applicationWindow.setDefaultSize(STANDARD_WINDOW_WIDTH, STANDARD_WINDOW_HEIGHT);
        applicationWindow.setSizeRequest(MIN_WINDOW_WIDTH, MIN_WINDOW_HEIGHT);

        titleLabel = new Label(PawPaint.APPLICATION_NAME);
        titleLabel.setEllipsize(EllipsizeMode.END);
        titleLabel.addCssClass("title");

        headerBar = new HeaderBar();
        headerBar.setTitleWidget(titleLabel);

        applicationWindow.setTitlebar(headerBar);
        applicationWindow.present();

        mainWindowMenu = new MainWindowMenu();

        mainWindowViewActions = new MainWindowViewActions(this);

        int size = 256;
        int layerSize = size;

        ColorFormat colorFormat = ColorFormats.RGBA8;
        byte[] pixelData = colorFormat.createPixelData();
        PawPaint.blendContext.pixelData = colorFormat.createPixelData();
        Color color = Color.create();

        Canvas canvas = new Canvas(colorFormat, size, size);

        Layer layer1 = new Layer(colorFormat, layerSize, layerSize, "layer1");
        Layer layer2 = new Layer(colorFormat, layerSize, layerSize, "layer2");
        Layer layer3 = new Layer(colorFormat, layerSize, layerSize, "layer3");

        LayerGroup layerGroup1 = new LayerGroup(colorFormat, "group1");
        layerGroup1.addNode(layer3);

        canvas.getMainLayerGroup().addNode(layer1);
        canvas.getMainLayerGroup().addNode(layer2);
        canvas.getMainLayerGroup().addNode(layerGroup1);

        layer1.setX(-size / 4);
        layer1.setY(-size / 4);

        layer2.setBlendMode(BlendModes.NORMAL);
        layer2.setComposeMode(ComposeModes.SRC_OVER);
        layer2.setX(size / 4);
        layer2.setY(size / 4);

        layer3.setOpacity(0.25f);
        layer3.setBlendMode(BlendModes.ADDITION);

        for (int y = 0; y < layerSize; y++) {
            for (int x = 0; x < layerSize; x++) {
                color.set((float) x / layerSize, (float) y / layerSize, 0.0f, 1.0f);
                color.set(1.0f, 1.0f, 0.0f, 0.5f);
                layer1.setTileMapPixel(x, y, color, pixelData);

                color.set(0.0f, (float) x / layerSize, (float) y / layerSize, 1.0f);
                color.set(0.0f, 0.0f, 1.0f, 0.5f);
                layer2.setTileMapPixel(x, y, color, pixelData);

                color.set((float) x / layerSize, (float) y / layerSize, 0.0f, 1.0f);
                layer3.setTileMapPixel(x, y, color, pixelData);
            }
        }

        canvas.getMainLayerGroup().blend();

        canvasArea = new CanvasArea(canvas);

        mainBox = new Box(Orientation.VERTICAL, 0);

        menuBox = new Box(Orientation.VERTICAL, 0);
        Separator menuSeparator = new Separator();

        menuBox.append(mainWindowMenu.getWindowBarBox());
        menuBox.append(menuSeparator);

        menuHeaderBox = new Box(Orientation.HORIZONTAL, 0);
        menuHeaderBox.append(mainWindowMenu.getHeaderBarBox());

        mainBox.append(menuBox);

        DockHandler dockHandler = new DockHandler(applicationWindow, canvasArea.getMainWidgetBox());

        mainBox.append(dockHandler.getMainWidgetBox());

        headerBar.packStart(menuHeaderBox);

        applicationWindow.setChild(mainBox);

        DockWindow dockWindow = new DockWindow(applicationWindow, false);
        LayersDockPanel layersDockPanel = new LayersDockPanel();
        layersDockPanel.setCanvas(canvas);
        dockWindow.addDockPanel(layersDockPanel);

        DockWindow dockWindow1 = new DockWindow(applicationWindow, false);
        dockWindow1.addDockPanel(new SimpleDockPanel());

        dockHandler.splitWidget(canvasArea.getMainWidgetBox(), dockWindow.getMainWidgetBox(), PositionType.BOTTOM);
        dockHandler.splitWidget(dockWindow.getMainWidgetBox(), dockWindow1.getMainWidgetBox(), PositionType.RIGHT);

        mainWindowViewActions.create();
        mainWindowViewActions.createNotify();
        mainWindowViewActions.createAccelerators();

        setMenuHeaderMode();
    }

    public ApplicationWindow getApplicationWindow() {
        return applicationWindow;
    }

    public MainWindowMenu getMenu() {
        return mainWindowMenu;
    }

    public CanvasArea getCanvasArea() {
        return canvasArea;
    }

    public void setTitle(String title) {
        if (title.isEmpty()) {
            titleLabel.setText(PawPaint.APPLICATION_NAME);
        } else {
            titleLabel.setText(title + " - " + PawPaint.APPLICATION_NAME);
        }
    }

    public void setMenuHeaderMode() {
        menuBox.setVisible(false);
        menuHeaderBox.setVisible(true);
        mainWindowMenu.setHeaderMode();
    }

    public void setMenuWindowMode() {
        menuBox.setVisible(true);
        menuHeaderBox.setVisible(false);
        mainWindowMenu.setWindowMode();
    }
}
