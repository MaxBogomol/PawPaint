package dev.maxbogomol.paw_paint.gui.window.dialog.canvas;

import dev.maxbogomol.paw_paint.PawPaint;
import dev.maxbogomol.paw_paint.gui.language.I18n;
import dev.maxbogomol.paw_paint.gui.settings.AppearanceSettings;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import org.gnome.gtk.*;

public class ChangeRotationDialogWindow {
    private final MainWindow mainWindow;

    private final Window window;
    private final Label titleLabel;
    private final HeaderBar headerBar;

    private final Box mainBox;
    private final Box inputBox;
    private final Box inputRowBox;
    private final Box checkRowBox;
    private final Box buttonBox;

    private final Label rotationLabel;
    private final Label degreeLabel;
    private final Adjustment adjustment;
    private final SpinButton rotationSpinButton;

    private final Label toCurrentLabel;
    private final CheckButton toCurrentCheckButton;

    private final Button cancelButton;
    private final Button applyButton;

    public ChangeRotationDialogWindow(MainWindow mainWindow) {
        this.mainWindow = mainWindow;

        titleLabel = new Label();
        titleLabel.addCssClass("title");

        headerBar = new HeaderBar();
        headerBar.setTitleWidget(titleLabel);
        headerBar.setShowTitleButtons(false);

        mainBox = new Box(Orientation.VERTICAL, 12);
        mainBox.addCssClass("pawpaint-window-content");

        inputBox = new Box(Orientation.VERTICAL, 12);

        inputRowBox = new Box(Orientation.HORIZONTAL, 6);

        rotationLabel = new Label(I18n.get("dialog.canvas.change_rotation.rotation"));

        double currentAngle = Math.toDegrees(mainWindow.getCanvasArea().getRotation());

        adjustment = new Adjustment(currentAngle, 0.0f, 360.0f, 15.0f, 45.0f, 0.0f);
        rotationSpinButton = new SpinButton(adjustment, 1.0f, 2);
        rotationSpinButton.setHexpand(true);
        rotationSpinButton.setNumeric(true);
        rotationSpinButton.setWrap(true);

        degreeLabel = new Label("°");
        degreeLabel.addCssClass("dim-label");

        inputRowBox.append(rotationLabel);
        inputRowBox.append(degreeLabel);
        inputRowBox.append(rotationSpinButton);

        checkRowBox = new Box(Orientation.HORIZONTAL, 0);

        toCurrentLabel = new Label(I18n.get("dialog.canvas.change_rotation.to_current"));
        toCurrentLabel.setXalign(0.0f);
        toCurrentLabel.setHexpand(true);
        toCurrentLabel.setHalign(Align.FILL);

        toCurrentCheckButton = new CheckButton();

        checkRowBox.append(toCurrentLabel);
        checkRowBox.append(toCurrentCheckButton);

        inputBox.append(inputRowBox);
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

        setTitle(I18n.get("dialog.canvas.change_rotation.title"));

        cancelButton.onClicked(window::close);
        applyButton.onClicked(this::applyRotation);
        rotationSpinButton.onActivate(this::applyRotation);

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
            rotationSpinButton.setValue(0.0f);
            adjustment.setLower(-360f);
        } else {
            double currentAngle = Math.toDegrees(mainWindow.getCanvasArea().getRotation());
            rotationSpinButton.setValue(currentAngle);
            adjustment.setLower(0.0f);
        }
        rotationSpinButton.update();
    }

    private void applyRotation() {
        rotationSpinButton.update();

        double rotation = rotationSpinButton.getValue();
        if (toCurrentCheckButton.getActive()) rotation = Math.toDegrees(mainWindow.getCanvasArea().getRotation()) + rotation;

        mainWindow.getCanvasArea().setRotation(Math.toRadians(rotation));
        window.close();
    }
}
