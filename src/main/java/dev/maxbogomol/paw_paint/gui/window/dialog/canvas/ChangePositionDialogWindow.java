package dev.maxbogomol.paw_paint.gui.window.dialog.canvas;

import dev.maxbogomol.paw_paint.PawPaint;
import dev.maxbogomol.paw_paint.gui.language.I18n;
import dev.maxbogomol.paw_paint.gui.settings.AppearanceSettings;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import org.gnome.gtk.*;

public class ChangePositionDialogWindow {
    private final MainWindow mainWindow;

    private final Window window;
    private final Label titleLabel;
    private final HeaderBar headerBar;

    private final Box mainBox;
    private final Box inputBox;
    private final Grid inputGrid;
    private final Box checkRowBox;
    private final Box buttonBox;

    private final Label xLabel;
    private final SpinButton xSpinButton;

    private final Label yLabel;
    private final SpinButton ySpinButton;

    private final Label toCurrentLabel;
    private final CheckButton toCurrentCheckButton;

    private final Button cancelButton;
    private final Button applyButton;

    public ChangePositionDialogWindow(MainWindow mainWindow) {
        this.mainWindow = mainWindow;

        titleLabel = new Label();
        titleLabel.addCssClass("title");

        headerBar = new HeaderBar();
        headerBar.setTitleWidget(titleLabel);
        headerBar.setShowTitleButtons(false);

        mainBox = new Box(Orientation.VERTICAL, 12);
        mainBox.addCssClass("pawpaint-window-content");

        inputBox = new Box(Orientation.VERTICAL, 12);

        inputGrid = new Grid();
        inputGrid.addCssClass("pawpaint-window-grid");

        double zoom = mainWindow.getCanvasArea().getZoom();
        double currentX = mainWindow.getCanvasArea().getCanvasOffsetX() / zoom;
        double currentY = mainWindow.getCanvasArea().getCanvasOffsetY() / zoom;

        xLabel = new Label(I18n.get("dialog.canvas.change_position.x"));

        Adjustment xAdjustment = new Adjustment(currentX, -128000.0f, 128000.0f, 10.0f, 100.0f, 0.0f);
        xSpinButton = new SpinButton(xAdjustment, 1.0f, 2);
        xSpinButton.setHexpand(true);
        xSpinButton.setNumeric(true);

        inputGrid.attach(xLabel, 0, 0, 1, 1);
        inputGrid.attach(xSpinButton, 1, 0, 1, 1);

        yLabel = new Label(I18n.get("dialog.canvas.change_position.y"));

        Adjustment yAdjustment = new Adjustment(currentY, -128000.0f, 128000.0f, 10.0f, 100.0f, 0.0f);
        ySpinButton = new SpinButton(yAdjustment, 1.0f, 2);
        xSpinButton.setHexpand(true);
        xSpinButton.setNumeric(true);

        inputGrid.attach(yLabel, 0, 1, 1, 1);
        inputGrid.attach(ySpinButton, 1, 1, 1, 1);

        checkRowBox = new Box(Orientation.HORIZONTAL, 0);

        toCurrentLabel = new Label(I18n.get("dialog.canvas.change_position.to_current"));
        toCurrentLabel.setXalign(0.0f);
        toCurrentLabel.setHexpand(true);
        toCurrentLabel.setHalign(Align.FILL);

        toCurrentCheckButton = new CheckButton();

        checkRowBox.append(toCurrentLabel);
        checkRowBox.append(toCurrentCheckButton);

        inputBox.append(inputGrid);
        inputBox.append(checkRowBox);

        buttonBox = new Box(Orientation.HORIZONTAL, 6);
        buttonBox.setVexpand(true);
        buttonBox.setHalign(Align.END);
        buttonBox.setValign(Align.END);
        buttonBox.addCssClass("pawpaint-window-actions");

        cancelButton = new Button();
        cancelButton.setLabel(I18n.get("dialog.cancel"));

        applyButton = new Button();
        applyButton.setLabel(I18n.get("dialog.apply"));
        applyButton.addCssClass("suggested-action");

        AppearanceSettings.DialogActionButtons dialogActionButtons = PawPaint.getInstance().getAppSettings().appearance.dialogActionButtons;
        switch (dialogActionButtons) {
            case HEADER: {
                headerBar.packStart(cancelButton);
                headerBar.packEnd(applyButton);

                mainBox.append(inputBox);
                break;
            }
            case BOTTOM: {
                buttonBox.append(cancelButton);
                buttonBox.append(applyButton);

                mainBox.append(inputBox);
                mainBox.append(buttonBox);
                break;
            }
        }

        window = new Window();
        window.setTitlebar(headerBar);
        window.setChild(mainBox);
        window.setTransientFor(mainWindow.getApplicationWindow());
        window.setModal(true);
        window.present();

        setTitle(I18n.get("dialog.canvas.change_position.title"));

        cancelButton.onClicked(window::close);
        applyButton.onClicked(this::applyPosition);
        xSpinButton.onActivate(ySpinButton::grabFocus);
        ySpinButton.onActivate(this::applyPosition);

        GestureClick labelGestureClick = new GestureClick();
        labelGestureClick.onReleased((nPress, x, y) -> toCurrentCheckButton.setActive(!toCurrentCheckButton.getActive()));
        toCurrentLabel.addController(labelGestureClick);

        toCurrentCheckButton.onToggled(this::onAddCheckButtonToggle);
    }

    private void setTitle(String title) {
        window.setTitle(title);
        titleLabel.setText(title);
    }

    private void onAddCheckButtonToggle() {
        if (toCurrentCheckButton.getActive()) {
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

        if (toCurrentCheckButton.getActive()) {
            x += mainWindow.getCanvasArea().getCanvasOffsetX();
            y += mainWindow.getCanvasArea().getCanvasOffsetY();
        }

        mainWindow.getCanvasArea().setPosition(x, y);
        window.close();
    }
}
