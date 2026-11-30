package com.restaurant.table;

import com.restaurant.shared.dto.CategoryDTO;
import com.restaurant.shared.dto.MenuItemDTO;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class MainController {
    private static final int TABLE_NUMBER = 8;

    private static final String[] ICONS = {
            "M4 12 h16 M6 12 a6 6 0 0 1 12 0",
            "M4 15 h16 M5 15 a7 7 0 0 1 14 0 M12 6 v2",
            "M12 3 c3 4 5 6 5 10 a5 5 0 0 1 -10 0 c0 -3 2 -4 3 -6 c1 1 1 2 2 3",
            "M4 11 h16 a8 8 0 0 1 -16 0 z",
            "M5 20 h14 M7 20 l-1 -8 h12 l-1 8 M8 12 a4 4 0 0 1 8 0",
            "M8 3 h8 c0 5 -1 8 -4 8 s-4 -3 -4 -8 M12 11 v9 M8 20 h8"};

    private List<CategoryDTO> categories = List.of();
    private List<MenuItemDTO> dishes = List.of();
    private Long categoryId;
    private boolean availableOnly;   // NEW: the "Available now" filter
    private boolean loaded;          // NEW: has the menu arrived yet?
    private String loadError;        // NEW: message if the server can't be reached
    private Timeline menuPoll;       // NEW: refreshes the menu every 10 seconds

    @FXML private Label tableBadge;
    @FXML private Label statusPill;
    @FXML private Label categoryTitle;
    @FXML private HBox chipBox;          // NEW
    @FXML private GridPane menuGrid;     // NEW (replaces the old ListView)
    @FXML private VBox categoryBox;
    @FXML private Label countBadge;
    @FXML private Label totalLabel;
    @FXML private Button sendBtn;

    @FXML
    private void initialize() {
        tableBadge.setText(String.format("TABLE %02d", TABLE_NUMBER));
        buildChips();
        showMenu();
        loadMenu(true);

        // NEW: poll the server so sold-out changes appear on their own
        menuPoll = new Timeline(new KeyFrame(Duration.seconds(10), e -> loadMenu(false)));
        menuPoll.setCycleCount(Timeline.INDEFINITE);
        menuPoll.play();
    }

    @FXML private void onCallServer() { }
    @FXML private void onClear() { }
    @FXML private void onSend() { }

    // ---------- Server data ----------

    private void loadMenu(boolean initial) {
        Thread t = new Thread(() -> {
            try {
                List<CategoryDTO> cats = new ArrayList<>(ApiClient.fetchCategories());
                cats.sort(Comparator.comparingInt(CategoryDTO::displayOrder));
                List<MenuItemDTO> items = ApiClient.fetchMenu();
                Platform.runLater(() -> applyMenu(cats, items));
            } catch (Exception e) {
                if (initial) {
                    Platform.runLater(() -> {
                        loadError = "We can't reach the kitchen system. Please call a server.";
                        showMenu();
                    });
                }
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void applyMenu(List<CategoryDTO> cats, List<MenuItemDTO> items) {
        // Only redraw when something actually changed, so the screen doesn't flicker.
        boolean changed = !loaded || loadError != null || !cats.equals(categories) || !items.equals(dishes);
        loaded = true;
        loadError = null;
        if (!changed) return;
        categories = cats;
        dishes = items;
        boolean known = categories.stream().anyMatch(c -> Objects.equals(c.id(), categoryId));
        if (!known && !categories.isEmpty()) {
            categoryId = categories.get(0).id();
        }
        buildCategoryPills();
        showMenu();
    }

    // ---------- Left rail and chips ----------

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
        keepOneSelected(group);
    }

    // NEW: "All dishes" / "Available now"
    private void buildChips() {
        ToggleGroup group = new ToggleGroup();
        for (String label : List.of("All dishes", "Available now")) {
            ToggleButton chip = new ToggleButton(label);
            chip.getStyleClass().add("chip");
            chip.setToggleGroup(group);
            chip.setSelected(label.equals("All dishes"));
            chip.setOnAction(e -> {
                availableOnly = label.equals("Available now");
                showMenu();
            });
            chipBox.getChildren().add(chip);
        }
        keepOneSelected(group);
    }

    // ---------- Dish grid (NEW) ----------

    private void showMenu() {
        categoryTitle.setText(categories.stream()
                .filter(c -> Objects.equals(c.id(), categoryId))
                .map(CategoryDTO::name).findFirst().orElse("Menu"));
        menuGrid.getChildren().clear();

        if (!loaded || dishes.isEmpty()) {
            Label msg = new Label(loadError != null ? loadError
                    : loaded ? "The menu is empty right now." : "Loading the menu...");
            msg.getStyleClass().add("empty-state");
            VBox box = new VBox(16, msg);
            box.setAlignment(Pos.CENTER);
            if (loadError != null) {
                Button retry = new Button("Try again");
                retry.getStyleClass().add("btn-primary");
                retry.setPrefWidth(220);
                retry.setOnAction(e -> loadMenu(true));
                box.getChildren().add(retry);
            }
            menuGrid.add(box, 0, 0, 2, 1);
            return;
        }

        List<MenuItemDTO> list = dishes.stream()
                .filter(d -> Objects.equals(d.categoryId(), categoryId))
                .filter(d -> !availableOnly || d.available())
                .toList();
        for (int i = 0; i < list.size(); i++) {
            menuGrid.add(card(list.get(i)), i % 2, i / 2);   // column = i % 2, row = i / 2
        }
        if (list.isEmpty()) {
            Label none = new Label("No dishes here right now.");
            none.getStyleClass().add("desc");
            menuGrid.add(none, 0, 0, 2, 1);
        }
    }

    private Node card(MenuItemDTO d) {
        StackPane photo = photo(d, 190);
        if (!d.available()) {
            Label sold = new Label("Sold out today");
            sold.getStyleClass().add("sold-label");
            photo.getChildren().add(sold);
        }

        Label name = new Label(d.name());
        name.getStyleClass().add("dish-name");
        name.setWrapText(true);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label price = new Label(money(d.price()));
        price.getStyleClass().add("price");
        HBox head = new HBox(10, name, spacer, price);

        Label desc = new Label(d.description() == null ? "" : d.description());
        desc.getStyleClass().add("desc");
        desc.setWrapText(true);
        desc.setMinHeight(44);
        desc.setMaxHeight(44);

        Button custom = new Button("Customize");
        custom.getStyleClass().add("btn-secondary");
        Button add = new Button("+ Add");
        add.getStyleClass().add("btn-primary");
        HBox.setHgrow(custom, Priority.ALWAYS);
        HBox.setHgrow(add, Priority.ALWAYS);
        custom.setMaxWidth(Double.MAX_VALUE);
        add.setMaxWidth(Double.MAX_VALUE);
        custom.setDisable(!d.available());
        add.setDisable(!d.available());
        custom.setOnAction(e -> { /* Stage 8: open the customize screen */ });
        add.setOnAction(e -> { /* Stage 7: add to the basket */ });

        VBox body = new VBox(10, head, desc, new HBox(12, custom, add));
        body.setPadding(new Insets(18, 20, 20, 20));
        VBox card = new VBox(photo, body);
        card.getStyleClass().add("card");
        if (!d.available()) card.getStyleClass().add("card-soldout");
        return card;
    }

    /** Gradient placeholder, with the server's photo on top if it loads. */
    private StackPane photo(MenuItemDTO d, double height) {
        int hue = (int) (((d.id() == null ? 0L : d.id()) * 47) % 360);
        Color a = Color.hsb(hue, 0.45, 0.30);
        Color b = Color.hsb((hue + 25) % 360, 0.55, 0.55);
        StackPane p = new StackPane();
        p.setMinHeight(height);
        p.setPrefHeight(height);
        p.setMaxHeight(height);
        p.setStyle("-fx-background-color: linear-gradient(to bottom right, " + hex(a) + ", " + hex(b) + ");");
        Label mark = new Label("L'Atelier");
        mark.getStyleClass().add("photo-mark");
        p.getChildren().add(mark);

        if (d.imageUrl() != null && !d.imageUrl().isBlank()) {
            Image img = new Image(ApiClient.SERVER + d.imageUrl(), 900, 0, true, true, true);
            ImageView iv = new ImageView(img);
            iv.setPreserveRatio(false);
            iv.setFitHeight(height);
            iv.fitWidthProperty().bind(p.widthProperty());
            p.getChildren().add(iv);
            img.errorProperty().addListener((o, was, failed) -> { if (failed) p.getChildren().remove(iv); });
        }

        // Rounded top corners: the clip is taller than the photo, so the bottom corners fall outside it.
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(p.widthProperty());
        clip.setHeight(height + 40);
        clip.setArcWidth(32);
        clip.setArcHeight(32);
        p.setClip(clip);
        return p;
    }

    // ---------- Helpers ----------

    private static void keepOneSelected(ToggleGroup group) {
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

    private static String money(BigDecimal v) {
        return String.format("$%,.2f", v == null ? BigDecimal.ZERO : v);
    }

    private static String hex(Color c) {
        return String.format("#%02X%02X%02X", (int) Math.round(c.getRed() * 255),
                (int) Math.round(c.getGreen() * 255), (int) Math.round(c.getBlue() * 255));
    }
}
