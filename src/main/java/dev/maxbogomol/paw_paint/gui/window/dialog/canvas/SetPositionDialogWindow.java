package dev.maxbogomol.paw_paint.gui.window.dialog.canvas;

import dev.maxbogomol.paw_paint.gui.language.I18n;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import org.gnome.gtk.*;
import org.gnome.pango.EllipsizeMode;

public class SetPositionDialogWindow {
    private final MainWindow mainWindow;

    private final Window window;
    private final Label titleLabel;
    private final HeaderBar headerBar;

    private final Box mainBox;
    private final Grid inputGrid;
    private final Box buttonBox;

    private final Label xLabel;
    private final SpinButton xSpinButton;

    private final Label yLabel;
    private final SpinButton ySpinButton;

    private final CheckButton addCheckButton;

    private final Button cancelButton;
    private final Button okButton;

    public SetPositionDialogWindow(MainWindow mainWindow) {
        this.mainWindow = mainWindow;

        titleLabel = new Label();
        titleLabel.setEllipsize(EllipsizeMode.END);
        titleLabel.addCssClass("title");

        headerBar = new HeaderBar();
        headerBar.setTitleWidget(titleLabel);
        headerBar.setShowTitleButtons(false);

        mainBox = new Box(Orientation.VERTICAL, 12);
        mainBox.addCssClass("pawpaint-dialog-content");

        inputGrid = new Grid();
        inputGrid.addCssClass("pawpaint-dialog-grid");

        double zoom = mainWindow.getCanvasArea().getZoom();
        double currentX = mainWindow.getCanvasArea().getCanvasOffsetX() / zoom;
        double currentY = mainWindow.getCanvasArea().getCanvasOffsetY() / zoom;

        xLabel = new Label(I18n.get("dialog.set_position.x"));

        Adjustment xAdjustment = new Adjustment(currentX, -128000.0f, 128000.0f, 10.0f, 100.0f, 0.0f);
        xSpinButton = new SpinButton(xAdjustment, 1.0f, 2);
        xSpinButton.setHexpand(true);
        xSpinButton.setNumeric(true);

        inputGrid.attach(xLabel, 0, 0, 1, 1);
        inputGrid.attach(xSpinButton, 1, 0, 1, 1);

        yLabel = new Label(I18n.get("dialog.set_position.y"));

        Adjustment yAdjustment = new Adjustment(currentY, -128000.0f, 128000.0f, 10.0f, 100.0f, 0.0f);
        ySpinButton = new SpinButton(yAdjustment, 1.0f, 2);
        xSpinButton.setHexpand(true);
        xSpinButton.setNumeric(true);

        inputGrid.attach(yLabel, 0, 1, 1, 1);
        inputGrid.attach(ySpinButton, 1, 1, 1, 1);

        addCheckButton = new CheckButton();
        addCheckButton.setLabel(I18n.get("dialog.set_position.add_current"));
        addCheckButton.setHalign(Align.START);

        buttonBox = new Box(Orientation.HORIZONTAL, 6);
        buttonBox.setHalign(Align.END);
        buttonBox.addCssClass("pawpaint-dialog-actions");

        cancelButton = new Button();
        cancelButton.setLabel(I18n.get("dialog.cancel"));

        okButton = new Button();
        okButton.setLabel(I18n.get("dialog.ok"));
        okButton.addCssClass("suggested-action");

        buttonBox.append(cancelButton);
        buttonBox.append(okButton);

        mainBox.append(inputGrid);
        mainBox.append(addCheckButton);
        mainBox.append(buttonBox);

        window = new Window();
        window.setTitlebar(headerBar);
        window.setChild(mainBox);
        window.setTransientFor(mainWindow.getApplicationWindow());
        window.setModal(true);
        window.present();

        setTitle(I18n.get("dialog.set_position.title"));

        cancelButton.onClicked(window::close);
        okButton.onClicked(this::applyPosition);
        xSpinButton.onActivate(this::applyPosition);
        ySpinButton.onActivate(this::applyPosition);
        addCheckButton.onToggled(this::onAddCheckButtonToggle);
    }

    private void setTitle(String title) {
        window.setTitle(title);
        titleLabel.setText(title);
    }

    private void onAddCheckButtonToggle() {
        if (addCheckButton.getActive()) {
            xSpinButton.setValue(0.0f);
            ySpinButton.setValue(0.0f);
        } else {
            double zoom = mainWindow.getCanvasArea().getZoom();
            double currentX = mainWindow.getCanvasArea().getCanvasOffsetX() / zoom;
            double currentY = mainWindow.getCanvasArea().getCanvasOffsetY() / zoom;
            xSpinButton.setValue(currentX);
            ySpinButton.setValue(currentY);
        }
        xSpinButton.update();
        ySpinButton.update();
    }

    private void applyPosition() {
        xSpinButton.update();
        ySpinButton.update();

        double zoom = mainWindow.getCanvasArea().getZoom();
        double x = xSpinButton.getValue() * zoom;
        double y = ySpinButton.getValue() * zoom;

        if (addCheckButton.getActive()) {
            x += mainWindow.getCanvasArea().getCanvasOffsetX();
            y += mainWindow.getCanvasArea().getCanvasOffsetY();
        }

        mainWindow.getCanvasArea().setPosition(x, y);
        window.close();
    }
}
