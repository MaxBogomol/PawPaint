package dev.maxbogomol.paw_paint.ui.window.dock_window.dock_panel;

import org.gnome.gio.Menu;
import org.gnome.gtk.Widget;

public interface IDockPanel {

    default String getTitle() {
        return "Dock panel";
    }

    default String getIcon() {
        return "edit-cut-symbolic";
    }

    Widget getWidget();

    default Menu getMenu() {
        return null;
    }

    default void updateLanguage() {}
}
