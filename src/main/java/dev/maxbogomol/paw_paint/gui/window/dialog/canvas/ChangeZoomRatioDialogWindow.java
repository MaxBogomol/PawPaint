package dev.maxbogomol.paw_paint.gui.window.dialog.canvas;

import dev.maxbogomol.paw_paint.PawPaint;
import dev.maxbogomol.paw_paint.gui.language.I18n;
import dev.maxbogomol.paw_paint.gui.settings.AppearanceSettings;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import org.gnome.gtk.*;

import java.util.Locale;

public class ChangeZoomRatioDialogWindow {
    private final MainWindow mainWindow;

    private final Window window;
    private final Label titleLabel;
    private final HeaderBar headerBar;

    private final Box mainBox;
    private final Box inputBox;
    private final Box inputRowBox;
    private final Box totalRowBox;
    private final Box checkRowBox;
    private final Box buttonBox;

    private final Label ratioLabel;
    private final Label colonLabel;
    private final SpinButton leftSpinButton;
    private final SpinButton rightSpinButton;

    private final Label totalLabel;
    private final Label totalZoomLabel;

    private final Label toCurrentLabel;
    private final CheckButton toCurrentCheckButton;

    private final Button cancelButton;
    private final Button applyButton;

    public ChangeZoomRatioDialogWindow(MainWindow mainWindow) {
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

        ratioLabel  = new Label(I18n.get("dialog.canvas.change_zoom_ratio.ratio"));

        colonLabel = new Label(":");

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

        inputRowBox.append(ratioLabel);
        inputRowBox.append(leftSpinButton);
        inputRowBox.append(colonLabel);
        inputRowBox.append(rightSpinButton);

        totalRowBox = new Box(Orientation.HORIZONTAL, 6);

        totalLabel = new Label(I18n.get("dialog.canvas.change_zoom_ratio.total"));

        totalZoomLabel = new Label();
        totalZoomLabel.addCssClass("dim-label");
        updateTotalLabel(totalZoomLabel);

        totalRowBox.append(totalLabel);
        totalRowBox.append(totalZoomLabel);

        checkRowBox = new Box(Orientation.HORIZONTAL, 0);

        toCurrentLabel = new Label(I18n.get("dialog.canvas.change_zoom_ratio.to_current"));
        toCurrentLabel.setXalign(0.0f);
        toCurrentLabel.setHexpand(true);
        toCurrentLabel.setHalign(Align.FILL);

        toCurrentCheckButton = new CheckButton();

        checkRowBox.append(toCurrentLabel);
        checkRowBox.append(toCurrentCheckButton);

        inputBox.append(inputRowBox);
        inputBox.append(totalRowBox);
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

        setTitle(I18n.get("dialog.canvas.change_zoom_ratio.title"));

        cancelButton.onClicked(window::close);
        applyButton.onClicked(this::applyZoom);
        leftSpinButton.onActivate(rightSpinButton::grabFocus);
        rightSpinButton.onActivate(this::applyZoom);

        leftSpinButton.onValueChanged(() -> updateTotalLabel(totalZoomLabel));
        rightSpinButton.onValueChanged(() -> updateTotalLabel(totalZoomLabel));

        GestureClick labelGestureClick = new GestureClick();
        labelGestureClick.onReleased((nPress, x, y) -> toCurrentCheckButton.setActive(!toCurrentCheckButton.getActive()));
        toCurrentLabel.addController(labelGestureClick);

        toCurrentCheckButton.onToggled(this::onApplyCheckButtonToggle);
    }

    private void setTitle(String title) {
        window.setTitle(title);
        titleLabel.setText(title);
    }

    private void updateTotalLabel(Label totalLabel) {
        double left = leftSpinButton.getValue();
        double right = rightSpinButton.getValue();
        double zoom = left / right * 100.0f;
        totalLabel.setText(String.format(Locale.getDefault(), "(%.2f%%)", zoom));
    }

    private void onApplyCheckButtonToggle() {
        if (toCurrentCheckButton.getActive()) {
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
        if (toCurrentCheckButton.getActive()) zoom = mainWindow.getCanvasArea().getZoom() * zoom;

        mainWindow.getCanvasArea().setZoom(zoom);
        window.close();
    }
}
