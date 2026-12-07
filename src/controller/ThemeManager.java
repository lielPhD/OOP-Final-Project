package controller;

import javafx.scene.Scene;
import javafx.scene.control.DialogPane;

import java.net.URL;

public final class ThemeManager {
    private static final String DARK_STYLESHEET = "/view/dark-mode.css";
    private static boolean darkMode;

    private ThemeManager() {
    }

    public static boolean isDarkMode() {
        return darkMode;
    }

    public static void setDarkMode(Scene scene, boolean enabled) {
        URL stylesheet = ThemeManager.class.getResource(DARK_STYLESHEET);
        if (stylesheet == null) {
            throw new IllegalStateException("Dark-mode stylesheet is missing: " + DARK_STYLESHEET);
        }
        String stylesheetUrl = stylesheet.toExternalForm();
        scene.getStylesheets().remove(stylesheetUrl);
        if (enabled) {
            scene.getStylesheets().add(stylesheetUrl);
        }
        darkMode = enabled;
    }

    public static void styleDialog(DialogPane dialogPane) {
        URL base = ThemeManager.class.getResource("/view/equipdesk.css");
        URL dark = ThemeManager.class.getResource(DARK_STYLESHEET);
        if (base == null || dark == null) {
            throw new IllegalStateException("Application stylesheets are missing.");
        }
        dialogPane.getStylesheets().setAll(base.toExternalForm());
        if (darkMode) {
            dialogPane.getStylesheets().add(dark.toExternalForm());
        }
    }
}
