package com.restaurant.table;

import com.restaurant.shared.dto.MenuItemDTO;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.List;

public class MainController {
    private static final int TABLE_NUMBER = 8;

    @FXML private Label tableBadge;
    @FXML private Label statusPill;
    @FXML private Label categoryTitle;
    @FXML private ListView<String> menuList;
    @FXML private Label countBadge;
    @FXML private Label totalLabel;
    @FXML private Button sendBtn;

    /** Runs automatically after the FXML is loaded. */
    @FXML
    private void initialize() {
        tableBadge.setText(String.format("TABLE %02d", TABLE_NUMBER));
        menuList.getItems().add("Loading the menu...");
        loadMenu();
    }

    @FXML private void onCallServer() { }
    @FXML private void onClear() { }
    @FXML private void onSend() { }

    private void loadMenu() {
        Thread t = new Thread(() -> {
            try {
                List<MenuItemDTO> menu = ApiClient.fetchMenu();
                Platform.runLater(() -> showMenu(menu));
            } catch (Exception e) {
                Platform.runLater(() -> menuList.getItems().setAll("Can't reach the server"));
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void showMenu(List<MenuItemDTO> menu) {
        menuList.getItems().clear();
        for (MenuItemDTO d : menu) {
            String status = d.available() ? "" : "  (sold out)";
            menuList.getItems().add(d.categoryName() + " - " + d.name() + " - " + d.price() + status);
        }
    }
}
