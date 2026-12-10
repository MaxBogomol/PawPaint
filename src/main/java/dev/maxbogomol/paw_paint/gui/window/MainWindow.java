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
import dev.maxbogomol.paw_paint.gui.action.MainWindowSettingActions;
import dev.maxbogomol.paw_paint.gui.action.MainWindowViewActions;
import dev.maxbogomol.paw_paint.gui.action.MainWindowWindowActions;
import dev.maxbogomol.paw_paint.gui.canvas.CanvasArea;
import dev.maxbogomol.paw_paint.gui.menu.MainWindowMenu;
import dev.maxbogomol.paw_paint.gui.window.dock_window.DockHandler;
import dev.maxbogomol.paw_paint.gui.window.dock_window.DockWindow;
import dev.maxbogomol.paw_paint.gui.window.dock_window.dock_panel.LayersDockPanel;
import dev.maxbogomol.paw_paint.gui.window.dock_window.dock_panel.SimpleDockPanel;
import org.gnome.gtk.*;
import org.gnome.pango.EllipsizeMode;

import java.util.ArrayList;
import java.util.List;

public class MainWindow {
    private static final int STANDARD_WINDOW_WIDTH = 1024;
    private static final int STANDARD_WINDOW_HEIGHT = 768;
    private static final int MIN_WINDOW_WIDTH = 256;
    private static final int MIN_WINDOW_HEIGHT = 192;

    private final List<DockWindow> floatingDockWindows = new ArrayList<>();
    private final List<DockWindow> dockedDockWindows = new ArrayList<>();

    private final Application application;

    private final ApplicationWindow applicationWindow;
    private final Label titleLabel;
    private final HeaderBar headerBar;

    private final Box mainBox;
    private final Box menuHeaderBox;
    private final Box menuBox;

    private MainWindowMenu mainWindowMenu;
    private CanvasArea canvasArea;
    private DockHandler dockHandler;

    private final MainWindowViewActions mainWindowViewActions;
    private final MainWindowSettingActions mainWindowSettingActions;
    private final MainWindowWindowActions mainWindowWindowActions;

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

        mainWindowMenu = new MainWindowMenu(this);

        mainWindowViewActions = new MainWindowViewActions(this);
        mainWindowSettingActions = new MainWindowSettingActions(this);
        mainWindowWindowActions = new MainWindowWindowActions(this);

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

        dockHandler = new DockHandler(this, canvasArea.getMainWidgetBox());

        mainBox.append(dockHandler.getMainWidgetBox());

        headerBar.packStart(menuHeaderBox);

        applicationWindow.setChild(mainBox);

        DockWindow dockWindow = new DockWindow(this);
        LayersDockPanel layersDockPanel = new LayersDockPanel();
        layersDockPanel.setCanvas(canvas);
        dockWindow.addDockPanel(layersDockPanel);
        dockWindow.addDockPanel(new SimpleDockPanel());
        dockWindow.addDockPanel(new SimpleDockPanel());
        dockWindow.addDockPanel(new SimpleDockPanel());
        dockWindow.addDockPanel(new SimpleDockPanel());
        dockWindow.addDockPanel(new SimpleDockPanel());
        addFloatingDockWindow(dockWindow);

        mainWindowViewActions.init();
        mainWindowViewActions.initNotifications();
        mainWindowViewActions.initAccelerators();
        mainWindowViewActions.initDefault();
        mainWindowSettingActions.init();
        mainWindowWindowActions.init();

        setMenuHeaderMode();

        applicationWindow.onCloseRequest(this::onCloseRequest);

        PawPaint.getInstance().addMainWindow(this);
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

    public DockHandler getDockHandler() {
        return dockHandler;
    }

    public String getTitle() {
        return titleLabel.getText();
    }

    public void setTitle(String title) {
        if (title.isEmpty()) {
            titleLabel.setText(PawPaint.APPLICATION_NAME);
        } else {
            titleLabel.setText(title + " - " + PawPaint.APPLICATION_NAME);
        }
        updateWindowMenu();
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

    public List<DockWindow> getFloatingDockWindows() {
        return floatingDockWindows;
    }

    public void addFloatingDockWindow(DockWindow dockWindow) {
        if (!floatingDockWindows.contains(dockWindow)) {
            floatingDockWindows.add(dockWindow);
            updateWindowMenu();
        }
    }

    public void removeFloatingDockWindow(DockWindow dockWindow) {
        floatingDockWindows.remove(dockWindow);
        updateWindowMenu();
    }

    public List<DockWindow> getDockedDockWindows() {
        return dockedDockWindows;
    }

    public void addDockedDockWindow(DockWindow dockWindow) {
        if (!dockedDockWindows.contains(dockWindow)) {
            dockedDockWindows.add(dockWindow);
        }
    }

    public void removeDockedDockWindow(DockWindow dockWindow) {
        dockedDockWindows.remove(dockWindow);
    }

    public void updateWindowMenu() {
        mainWindowMenu.updateWindowMenu();
    }

    public void updateLanguage() {
        mainWindowMenu.updateLanguage();
        if (mainWindowViewActions.isWindowMenuText()) {
            mainWindowMenu.setTextMode();
        }

        for (DockWindow dockWindow : floatingDockWindows) {
            dockWindow.updateLanguage();
        }
        for (DockWindow dockWindow : dockedDockWindows) {
            dockWindow.updateLanguage();
        }
    }

    public boolean onCloseRequest() {
        for (DockWindow dockWindow : new ArrayList<>(floatingDockWindows)) {
            if (dockWindow.getWindow() != null) {
                dockWindow.getWindow().close();
            }
        }

        floatingDockWindows.clear();
        dockedDockWindows.clear();
        PawPaint.getInstance().removeMainWindow(this);

        return false;
    }
}
