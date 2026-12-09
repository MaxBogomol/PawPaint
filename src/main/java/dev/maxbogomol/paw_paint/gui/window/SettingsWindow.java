package dev.maxbogomol.paw_paint.gui.window;

import dev.maxbogomol.paw_paint.gui.language.I18n;
import org.gnome.gtk.*;

public class SettingsWindow {
    private static final int STANDARD_WINDOW_WIDTH = 1024;
    private static final int STANDARD_WINDOW_HEIGHT = 768;

    private final MainWindow mainWindow;

    private final Window window;
    private final Label titleLabel;
    private final HeaderBar headerBar;

    private final Box mainBox;

    public SettingsWindow(MainWindow mainWindow) {
        this.mainWindow = mainWindow;

        titleLabel = new Label();
        titleLabel.addCssClass("title");

        headerBar = new HeaderBar();
        headerBar.setTitleWidget(titleLabel);

        mainBox = new Box(Orientation.VERTICAL, 12);
        mainBox.addCssClass("pawpaint-window-content");

        window = new Window();
        window.setDefaultSize(STANDARD_WINDOW_WIDTH, STANDARD_WINDOW_HEIGHT);
        window.setTitlebar(headerBar);
        window.setChild(mainBox);
        window.setTransientFor(mainWindow.getApplicationWindow());
        window.setModal(true);
        window.present();

        setTitle(I18n.get("window.settings.title"));
    }

    public Window getWindow() {
        return window;
    }

    private void setTitle(String title) {
        window.setTitle(title);
        titleLabel.setText(title);
    }
}
