package view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import controller.AppController;
import controller.LoginController;
import controller.WorkspaceController;
import controller.ThemeManager;

import java.io.IOException;

public class EquipDeskApp extends Application {
    private final AppController appController = new AppController();

    public EquipDeskApp() throws IOException {
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Login.fxml"));
        loader.setControllerFactory(controllerType -> {
            if (controllerType == LoginController.class) {
                return new LoginController(appController, () -> showWorkspace(primaryStage));
            }
            throw new IllegalStateException("Unsupported FXML controller: " + controllerType.getName());
        });
        Parent root = loader.load();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/view/equipdesk.css").toExternalForm());
        ThemeManager.setDarkMode(scene, ThemeManager.isDarkMode());
        configureResponsiveText(scene);

        primaryStage.setTitle("EquipDesk");
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(560);
        primaryStage.setScene(scene);
        primaryStage.setFullScreenExitHint("Press ESC to leave full screen.");
        primaryStage.setMaximized(true);
        primaryStage.show();
        primaryStage.setFullScreen(true);
    }

    private void showWorkspace(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Workspace.fxml"));
            loader.setControllerFactory(type -> {
                if (type == WorkspaceController.class) {
                    return new WorkspaceController(appController, () -> showLogin(stage));
                }
                throw new IllegalStateException("Unsupported FXML controller: " + type.getName());
            });
            stage.getScene().setRoot(loader.load());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not open the equipment workspace.", exception);
        }
    }

    private void showLogin(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Login.fxml"));
            loader.setControllerFactory(type -> {
                if (type == LoginController.class) {
                    return new LoginController(appController, () -> showWorkspace(stage));
                }
                throw new IllegalStateException("Unsupported FXML controller: " + type.getName());
            });
            stage.getScene().setRoot(loader.load());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not return to the login screen.", exception);
        }
    }

    private void configureResponsiveText(Scene scene) {
        Runnable update = () -> {
            double widthScale = scene.getWidth() / 1440.0;
            double heightScale = scene.getHeight() / 900.0;
            double scale = Math.max(0.85, Math.min(1.4, Math.min(widthScale, heightScale)));
            scene.getRoot().setStyle(String.format(java.util.Locale.ROOT,
                    "-fx-font-size: %.2fpx;", 12.0 * scale));
        };
        scene.widthProperty().addListener((observable, oldValue, newValue) -> update.run());
        scene.heightProperty().addListener((observable, oldValue, newValue) -> update.run());
        scene.rootProperty().addListener((observable, oldRoot, newRoot) -> update.run());
        update.run();
    }
}
