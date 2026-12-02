package com.restaurant.table;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

public class TableClientApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // The FXML root is already the StackPane that carries the dark background.
        Parent ui = new FXMLLoader(getClass().getResource("/main.fxml")).load();

        Scene scene = new Scene(ui, 1400, 900);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setTitle("L'Atelier USIU");
        stage.setScene(scene);

        // Kiosk mode: the table tablet is always full screen. Staff exit with Ctrl+Shift+Q.
        stage.setFullScreenExitHint("");
        stage.setFullScreenExitKeyCombination(KeyCombination.keyCombination("Ctrl+Shift+Q"));
        stage.setFullScreen(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
