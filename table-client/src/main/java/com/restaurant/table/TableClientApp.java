package com.restaurant.table;

import com.restaurant.shared.dto.MenuItemDTO;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.util.List;

public class TableClientApp extends Application {

    private final ListView<String> list = new ListView<>();

    @Override
    public void start(Stage stage) {
        list.getItems().add("Loading the menu...");
        stage.setTitle("L'Atelier USIU");
        stage.setScene(new Scene(list, 800, 500));
        stage.show();
        loadMenu();
    }

    private void loadMenu() {
        Thread t = new Thread(() -> {
            try {
                List<MenuItemDTO> menu = ApiClient.fetchMenu();
                Platform.runLater(() -> showMenu(menu));
            } catch (Exception e) {
                Platform.runLater(() -> list.getItems().setAll("Can't reach the server"));
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void showMenu(List<MenuItemDTO> menu) {
        list.getItems().clear();
        for (MenuItemDTO d : menu) {
            String status = d.available() ? "" : "  (sold out)";
            list.getItems().add(d.categoryName() + " - " + d.name() + " - " + d.price() + status);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}