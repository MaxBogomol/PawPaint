package dev.maxbogomol.paw_paint.gui.window.dialog.canvas;

import dev.maxbogomol.paw_paint.gui.language.I18n;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import org.gnome.gtk.*;
import org.gnome.pango.EllipsizeMode;

public class SetRotationDialogWindow {
    private final MainWindow mainWindow;

    private final Window window;
    private final Label titleLabel;
    private final HeaderBar headerBar;

    private final Box mainBox;
    private final Box inputBox;
    private final Box buttonBox;

    private final Label rotationLabel;
    private final Adjustment adjustment;
    private final SpinButton rotationSpinButton;
    private final Label degreeLabel;

    private final CheckButton addCheckButton;

    private final Button cancelButton;
    private final Button okButton;

    public SetRotationDialogWindow(MainWindow mainWindow) {
        this.mainWindow = mainWindow;

        titleLabel = new Label();
        titleLabel.setEllipsize(EllipsizeMode.END);
        titleLabel.addCssClass("title");

        headerBar = new HeaderBar();
        headerBar.setTitleWidget(titleLabel);
        headerBar.setShowTitleButtons(false);

        mainBox = new Box(Orientation.VERTICAL, 12);
        mainBox.addCssClass("pawpaint-dialog-content");

        inputBox = new Box(Orientation.HORIZONTAL, 6);

        rotationLabel = new Label(I18n.get("dialog.set_rotation.rotation"));

        double currentAngle = Math.toDegrees(mainWindow.getCanvasArea().getRotation());

        adjustment = new Adjustment(currentAngle, 0.0f, 360.0f, 15.0f, 45.0f, 0.0f);
        rotationSpinButton = new SpinButton(adjustment, 1.0f, 2);
        rotationSpinButton.setHexpand(true);
        rotationSpinButton.setNumeric(true);
        rotationSpinButton.setWrap(true);

        degreeLabel = new Label("°");

        inputBox.append(rotationLabel);
        inputBox.append(rotationSpinButton);
        inputBox.append(degreeLabel);

        addCheckButton = new CheckButton();
        addCheckButton.setLabel(I18n.get("dialog.set_rotation.add_current"));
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

        mainBox.append(inputBox);
        mainBox.append(addCheckButton);
        mainBox.append(buttonBox);

        window = new Window();
        window.setTitlebar(headerBar);
        window.setChild(mainBox);
        window.setTransientFor(mainWindow.getApplicationWindow());
        window.setModal(true);
        window.present();

        setTitle(I18n.get("dialog.set_rotation.title"));

        cancelButton.onClicked(window::close);
        okButton.onClicked(this::applyRotation);
        rotationSpinButton.onActivate(this::applyRotation);
        addCheckButton.onToggled(this::onAddCheckButtonToggle);
    }

    private void setTitle(String title) {
        window.setTitle(title);
        titleLabel.setText(title);
    }

    private void onAddCheckButtonToggle() {
        if (addCheckButton.getActive()) {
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
        if (addCheckButton.getActive()) rotation = Math.toDegrees(mainWindow.getCanvasArea().getRotation()) + rotation;

        mainWindow.getCanvasArea().setRotation(Math.toRadians(rotation));
        window.close();
    }
}
