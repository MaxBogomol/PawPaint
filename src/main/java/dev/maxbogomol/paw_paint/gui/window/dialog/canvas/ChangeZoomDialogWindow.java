package dev.maxbogomol.paw_paint.gui.window.dialog.canvas;

import dev.maxbogomol.paw_paint.PawPaint;
import dev.maxbogomol.paw_paint.gui.canvas.CanvasArea;
import dev.maxbogomol.paw_paint.gui.language.I18n;
import dev.maxbogomol.paw_paint.gui.settings.AppearanceSettings;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import org.gnome.gtk.*;

public class ChangeZoomDialogWindow {
    private final MainWindow mainWindow;

    private final Window window;
    private final Label titleLabel;
    private final HeaderBar headerBar;

    private final Box mainBox;
    private final Box inputBox;
    private final Box inputRowBox;
    private final Box checkRowBox;
    private final Box buttonBox;

    private final Label zoomLabel;
    private final Label percentLabel;
    private final SpinButton zoomSpinButton;

    private final Label toCurrentLabel;
    private final CheckButton toCurrentCheckButton;

    private final Button cancelButton;
    private final Button applyButton;

    public ChangeZoomDialogWindow(MainWindow mainWindow) {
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

        zoomLabel = new Label(I18n.get("dialog.canvas.change_zoom.zoom"));

        percentLabel = new Label("%");
        percentLabel.addCssClass("dim-label");

        double minPercent = CanvasArea.MIN_ZOOM * 100.0f;
        double maxPercent = CanvasArea.MAX_ZOOM * 100.0f;
        double currentPercent = mainWindow.getCanvasArea().getZoom() * 100.0f;

        Adjustment adjustment = new Adjustment(currentPercent, minPercent, maxPercent, 10.0f, 50.0f, 0.0f);
        zoomSpinButton = new SpinButton(adjustment, 1.0f, 2);
        zoomSpinButton.setHexpand(true);
        zoomSpinButton.setNumeric(true);

        inputRowBox.append(zoomLabel);
        inputRowBox.append(percentLabel);
        inputRowBox.append(zoomSpinButton);

        checkRowBox = new Box(Orientation.HORIZONTAL, 0);

        toCurrentLabel = new Label(I18n.get("dialog.canvas.change_zoom.to_current"));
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

        setTitle(I18n.get("dialog.canvas.change_zoom.title"));

        cancelButton.onClicked(window::close);
        applyButton.onClicked(this::applyZoom);

        zoomSpinButton.onActivate(this::applyZoom);

        GestureClick labelGestureClick = new GestureClick();
        labelGestureClick.onReleased((nPress, x, y) -> toCurrentCheckButton.setActive(!toCurrentCheckButton.getActive()));
        toCurrentLabel.addController(labelGestureClick);

        toCurrentCheckButton.onToggled(this::onToCurrentCheckButtonToggle);
    }

    private void setTitle(String title) {
        window.setTitle(title);
        titleLabel.setText(title);
    }

    private void onToCurrentCheckButtonToggle() {
        if (toCurrentCheckButton.getActive()) {
            zoomSpinButton.setValue(100.0f);
        } else {
            double currentPercent = mainWindow.getCanvasArea().getZoom() * 100.0f;
            zoomSpinButton.setValue(currentPercent);
        }
        zoomSpinButton.update();
    }

    private void applyZoom() {
        zoomSpinButton.update();

        double zoom = zoomSpinButton.getValue() / 100.0f;
        if (toCurrentCheckButton.getActive()) zoom = mainWindow.getCanvasArea().getZoom() * zoom;

        mainWindow.getCanvasArea().setZoom(zoom);
        window.close();
    }
}
