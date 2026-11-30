package com.restaurant.table;

import com.restaurant.shared.dto.CategoryDTO;
import com.restaurant.shared.dto.MenuItemDTO;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class MainController {
    private static final int TABLE_NUMBER = 8;

    // NEW: one thin-line icon per category button
    private static final String[] ICONS = {
            "M4 12 h16 M6 12 a6 6 0 0 1 12 0",
            "M4 15 h16 M5 15 a7 7 0 0 1 14 0 M12 6 v2",
            "M12 3 c3 4 5 6 5 10 a5 5 0 0 1 -10 0 c0 -3 2 -4 3 -6 c1 1 1 2 2 3",
            "M4 11 h16 a8 8 0 0 1 -16 0 z",
            "M5 20 h14 M7 20 l-1 -8 h12 l-1 8 M8 12 a4 4 0 0 1 8 0",
            "M8 3 h8 c0 5 -1 8 -4 8 s-4 -3 -4 -8 M12 11 v9 M8 20 h8"};

    // NEW: data we keep after loading from the server
    private List<CategoryDTO> categories = List.of();
    private List<MenuItemDTO> dishes = List.of();
    private Long categoryId;

    @FXML private Label tableBadge;
    @FXML private Label statusPill;
    @FXML private Label categoryTitle;
    @FXML private ListView<String> menuList;
    @FXML private VBox categoryBox;          // NEW: matches fx:id in main.fxml
    @FXML private Label countBadge;
    @FXML private Label totalLabel;
    @FXML private Button sendBtn;

    @FXML
    private void initialize() {
        tableBadge.setText(String.format("TABLE %02d", TABLE_NUMBER));
        menuList.getItems().add("Loading the menu...");
        loadMenu();
    }

    @FXML private void onCallServer() { }
    @FXML private void onClear() { }
    @FXML private void onSend() { }

    // ---------- Server data ----------

    private void loadMenu() {
        Thread t = new Thread(() -> {
            try {
                List<CategoryDTO> cats = new ArrayList<>(ApiClient.fetchCategories());   // NEW
                cats.sort(Comparator.comparingInt(CategoryDTO::displayOrder));           // NEW
                List<MenuItemDTO> items = ApiClient.fetchMenu();
                Platform.runLater(() -> applyMenu(cats, items));
            } catch (Exception e) {
                Platform.runLater(() -> menuList.getItems().setAll("Can't reach the server"));
            }
        });
        t.setDaemon(true);
        t.start();
    }

    // NEW: store the data, then build the buttons and fill the list
    private void applyMenu(List<CategoryDTO> cats, List<MenuItemDTO> items) {
        categories = cats;
        dishes = items;
        boolean known = categories.stream().anyMatch(c -> Objects.equals(c.id(), categoryId));
        if (!known && !categories.isEmpty()) {
            categoryId = categories.get(0).id();
        }
        buildCategoryPills();
        showMenu();
    }

    // ---------- Category buttons (NEW) ----------

    private void buildCategoryPills() {
        categoryBox.getChildren().clear();
        ToggleGroup group = new ToggleGroup();
        for (int i = 0; i < categories.size(); i++) {
            CategoryDTO c = categories.get(i);
            ToggleButton b = new ToggleButton(c.name(), icon(ICONS[i % ICONS.length]));
            b.getStyleClass().add("nav-pill");
            b.setToggleGroup(group);
            b.setMaxWidth(Double.MAX_VALUE);
            b.setSelected(Objects.equals(c.id(), categoryId));
            b.setOnAction(e -> {
                categoryId = c.id();
                showMenu();
            });
            categoryBox.getChildren().add(b);
        }
        // Tapping the selected button again must not leave nothing selected.
        group.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null && old != null) old.setSelected(true);
        });
    }

    private SVGPath icon(String path) {
        SVGPath p = new SVGPath();
        p.setContent(path);
        p.getStyleClass().add("icon");
        return p;
    }

    // ---------- Menu list (now filtered by category) ----------

    private void showMenu() {
        categoryTitle.setText(categories.stream()
                .filter(c -> Objects.equals(c.id(), categoryId))
                .map(CategoryDTO::name).findFirst().orElse("Menu"));
        menuList.getItems().clear();
        for (MenuItemDTO d : dishes) {
            if (!Objects.equals(d.categoryId(), categoryId)) continue;
            String status = d.available() ? "" : "  (sold out)";
            menuList.getItems().add(d.name() + " - " + d.price() + status);
        }
    }
}
