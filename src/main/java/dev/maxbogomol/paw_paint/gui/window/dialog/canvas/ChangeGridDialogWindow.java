package dev.maxbogomol.paw_paint.gui.window.dialog.canvas;

import dev.maxbogomol.paw_paint.PawPaint;
import dev.maxbogomol.paw_paint.gui.language.I18n;
import dev.maxbogomol.paw_paint.gui.settings.AppearanceSettings;
import dev.maxbogomol.paw_paint.gui.window.MainWindow;
import org.gnome.gtk.*;

public class ChangeGridDialogWindow {
    private final MainWindow mainWindow;

    private final Window window;
    private final Label titleLabel;
    private final HeaderBar headerBar;

    private final Box mainBox;
    private final Box inputBox;
    private final Grid inputGrid;
    private final Box buttonBox;

    private final Label widthLabel;
    private final SpinButton widthSpinButton;

    private final Label heightLabel;
    private final SpinButton heightSpinButton;

    private final Button cancelButton;
    private final Button applyButton;

    public ChangeGridDialogWindow(MainWindow mainWindow) {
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

        widthLabel = new Label(I18n.get("dialog.canvas.change_grid.width"));

        Adjustment widthAdjustment = new Adjustment(mainWindow.getCanvasArea().getGridStepX(), 1.0f, 12800.0f, 1.0f, 16.0f, 0.0f);
        widthSpinButton = new SpinButton(widthAdjustment, 1.0f, 0);
        widthSpinButton.setHexpand(true);
        widthSpinButton.setNumeric(true);

        inputGrid.attach(widthLabel, 0, 0, 1, 1);
        inputGrid.attach(widthSpinButton, 1, 0, 1, 1);

        heightLabel = new Label(I18n.get("dialog.canvas.change_grid.height"));

        Adjustment heightAdjustment = new Adjustment(mainWindow.getCanvasArea().getGridStepY(), 1.0f, 12800.0f, 1.0f, 16.0f, 0.0f);
        heightSpinButton = new SpinButton(heightAdjustment, 1.0f, 0);
        widthSpinButton.setHexpand(true);
        widthSpinButton.setNumeric(true);

        inputGrid.attach(heightLabel, 0, 1, 1, 1);
        inputGrid.attach(heightSpinButton, 1, 1, 1, 1);

        inputBox.append(inputGrid);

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

        setTitle(I18n.get("dialog.canvas.change_grid.title"));

        cancelButton.onClicked(window::close);
        applyButton.onClicked(this::applyGrid);
        widthSpinButton.onActivate(heightSpinButton::grabFocus);
        heightSpinButton.onActivate(this::applyGrid);
    }

    private void setTitle(String title) {
        window.setTitle(title);
        titleLabel.setText(title);
    }

    private void applyGrid() {
        widthSpinButton.update();
        heightSpinButton.update();

        int width = widthSpinButton.getValueAsInt();
        int height = heightSpinButton.getValueAsInt();

        mainWindow.getCanvasArea().setGridSteps(width, height);
        window.close();
    }
}
