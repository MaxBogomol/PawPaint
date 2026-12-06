package dev.maxbogomol.paw_paint.gui.window.dialog.canvas;

import dev.maxbogomol.paw_paint.gui.language.I18n;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import org.gnome.gtk.*;
import org.gnome.pango.EllipsizeMode;

import java.util.Locale;

public class SetZoomRatioDialogWindow {
    private final MainWindow mainWindow;

    private final Window window;
    private final Label titleLabel;
    private final HeaderBar headerBar;

    private final Box mainBox;
    private final Box inputBox;
    private final Box buttonBox;

    private final Label ratioLabel;
    private final SpinButton leftSpinButton;
    private final SpinButton rightSpinButton;
    private final Label colonLabel;
    private final Label zoomTotalLabel;

    private final CheckButton applyCheckButton;

    private final Button cancelButton;
    private final Button okButton;

    public SetZoomRatioDialogWindow(MainWindow mainWindow) {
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

        ratioLabel  = new Label(I18n.get("dialog.set_zoom_ratio.ratio"));

        double zoom = mainWindow.getCanvasArea().getZoom();
        double ratioLeft = 1;
        double ratioRight = 1;

        if (zoom >= 1.0) {
            ratioLeft = (int) Math.round(zoom);
        } else if (zoom > 0.0) {
            ratioRight = (int) Math.round(1.0f / zoom);
        }

        Adjustment leftAdjustment = new Adjustment(ratioLeft, 1.0f, 256.0f, 1.0f, 10.0f, 0.0f);
        leftSpinButton = new SpinButton(leftAdjustment, 1.0f, 0);
        leftSpinButton.setHexpand(true);
        leftSpinButton.setNumeric(true);

        Adjustment rightAdjustment = new Adjustment(ratioRight, 1.0f, 256.0f, 1.0f, 10.0f, 0.0f);
        rightSpinButton = new SpinButton(rightAdjustment, 1.0f, 0);
        rightSpinButton.setHexpand(true);
        rightSpinButton.setNumeric(true);

        colonLabel = new Label(":");

        zoomTotalLabel = new Label();
        zoomTotalLabel.addCssClass("dim-label");
        updateTotalLabel(zoomTotalLabel);

        inputBox.append(ratioLabel);
        inputBox.append(leftSpinButton);
        inputBox.append(colonLabel);
        inputBox.append(rightSpinButton);
        inputBox.append(zoomTotalLabel);

        applyCheckButton = new CheckButton();
        applyCheckButton.setLabel(I18n.get("dialog.set_zoom_ratio.apply_current"));
        applyCheckButton.setHalign(Align.START);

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
        mainBox.append(applyCheckButton);
        mainBox.append(buttonBox);

        window = new Window();
        window.setTitlebar(headerBar);
        window.setChild(mainBox);
        window.setTransientFor(mainWindow.getApplicationWindow());
        window.setModal(true);
        window.present();

        setTitle(I18n.get("dialog.set_zoom_ratio.title"));

        cancelButton.onClicked(window::close);
        okButton.onClicked(this::applyZoom);
        leftSpinButton.onActivate(this::applyZoom);
        rightSpinButton.onActivate(this::applyZoom);
        leftSpinButton.onValueChanged(() -> updateTotalLabel(zoomTotalLabel));
        rightSpinButton.onValueChanged(() -> updateTotalLabel(zoomTotalLabel));
        applyCheckButton.onToggled(this::onApplyCheckButtonToggle);
    }

    private void setTitle(String title) {
        window.setTitle(title);
        titleLabel.setText(title);
    }

    private void updateTotalLabel(Label totalLabel) {
        double left = leftSpinButton.getValue();
        double right = rightSpinButton.getValue();
        double zoom = left / right * 100.0f;
        totalLabel.setText(String.format(Locale.US, "(%.2f%%)", zoom));
    }

    private void onApplyCheckButtonToggle() {
        if (applyCheckButton.getActive()) {
            leftSpinButton.setValue(1.0f);
            rightSpinButton.setValue(1.0f);
        } else {
            double zoom = mainWindow.getCanvasArea().getZoom();
            double ratioLeft = 1;
            double ratioRight = 1;

            if (zoom >= 1.0) {
                ratioLeft = (int) Math.round(zoom);
            } else if (zoom > 0.0) {
                ratioRight = (int) Math.round(1.0f / zoom);
            }

            leftSpinButton.setValue(ratioLeft);
            rightSpinButton.setValue(ratioRight);
        }
        leftSpinButton.update();
        rightSpinButton.update();
    }

    private void applyZoom() {
        leftSpinButton.update();
        rightSpinButton.update();

        double left = leftSpinButton.getValue();
        double right = rightSpinButton.getValue();
        double zoom = left / right;
        if (applyCheckButton.getActive()) zoom = mainWindow.getCanvasArea().getZoom() * zoom;

        mainWindow.getCanvasArea().setZoom(zoom);
        window.close();
    }
}
