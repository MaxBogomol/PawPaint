package dev.maxbogomol.paw_paint.ui;

import dev.maxbogomol.paw_paint.Main;
import dev.maxbogomol.paw_paint.core.canvas.layer.LayerBoundsContext;
import dev.maxbogomol.paw_paint.core.color.blend.BlendContext;
import dev.maxbogomol.paw_paint.ui.language.Languages;
import dev.maxbogomol.paw_paint.ui.settings.AppSettings;
import dev.maxbogomol.paw_paint.ui.window.MainWindow;
import org.gnome.gdk.Display;
import org.gnome.gio.ApplicationFlags;
import org.gnome.gtk.Application;
import org.gnome.gtk.CssProvider;
import org.gnome.gtk.Gtk;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PawPaint {
    private static final String APPLICATION_ID = "dev.maxbogomol.paw_paint";
    public static final String APPLICATION_NAME = "Paw Paint";
    public static final String APPLICATION_VERSION = "0.1";
    public static final String COMPATIBILITY_VERSION = "0.1";

    public static PawPaint instance;

    private final Application application;

    private final AppSettings appSettings = new AppSettings();

    private final List<MainWindow> mainWindows = new ArrayList<>();

    public static BlendContext blendContext = BlendContext.create();
    public static LayerBoundsContext layerBoundsContext = LayerBoundsContext.create();

    public PawPaint() {
        application = new Application(APPLICATION_ID, ApplicationFlags.DEFAULT_FLAGS);

        application.onStartup(() -> {
            appSettings.initDefault();

            Languages.init();
            Languages.loadLanguage(appSettings.general.language);

            loadCssStyle();
        });

        application.onActivate(this::createNewWindow);
    }

    private void loadCssStyle() {
        CssProvider cssProvider = new CssProvider();

        try (InputStream inputStream = Main.class.getResourceAsStream("/styles/style.css")) {
            if (inputStream != null) {
                cssProvider.loadFromBytes(inputStream.readAllBytes());
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Gtk.styleContextAddProviderForDisplay(Objects.requireNonNull(Display.getDefault()),
                cssProvider,
                Gtk.STYLE_PROVIDER_PRIORITY_APPLICATION
        );
    }

    public void runApplication(String[] args) {
        application.run(args);
    }

    public static PawPaint getInstance() {
        return instance;
    }

    public Application getApplication() {
        return application;
    }

    public AppSettings getAppSettings() {
        return appSettings;
    }

    public List<MainWindow> getMainWindows() {
        return mainWindows;
    }

    public void addMainWindow(MainWindow mainWindow) {
        if (!mainWindows.contains(mainWindow)) {
            mainWindows.add(mainWindow);
            updateMainWindowsMenu();
        }
    }

    public void removeMainWindow(MainWindow mainWindow) {
        mainWindows.remove(mainWindow);
        updateMainWindowsMenu();
    }

    public void updateMainWindowsMenu() {
        for (MainWindow mainWindow : mainWindows) {
            mainWindow.updateWindowMenu();
        }
    }

    public void updateWindowsLanguage() {
        Languages.loadLanguage(appSettings.general.language);

        for (MainWindow mainWindow : mainWindows) {
            mainWindow.updateLanguage();
        }
    }

    public void createNewWindow() {
        new MainWindow(application);
    }
}
