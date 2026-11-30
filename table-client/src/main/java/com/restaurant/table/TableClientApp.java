package com.restaurant.table;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class TableClientApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Parent ui = new FXMLLoader(getClass().getResource("/main.fxml")).load();
        StackPane root = new StackPane(ui);
        root.getStyleClass().add("root-bg");

        Scene scene = new Scene(root, 1400, 900);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setTitle("L'Atelier USIU");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
