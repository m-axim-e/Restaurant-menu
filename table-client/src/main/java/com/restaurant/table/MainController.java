package com.restaurant.table;

import com.restaurant.shared.dto.CategoryDTO;
import com.restaurant.shared.dto.ExtraDTO;
import com.restaurant.shared.dto.MenuItemDTO;
import com.restaurant.shared.enums.Doneness;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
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
import javafx.animation.PauseTransition;
import com.restaurant.shared.dto.OrderDTO;
import com.restaurant.shared.dto.OrderItemDTO;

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
    private boolean availableOnly;
    private boolean loaded;
    private String loadError;
    private Timeline menuPoll;
    private boolean offline;            // true while the server can't be reached after the menu had loaded
    private boolean sending;            // true while an order is on its way to the server
    private Long trackedOrderId;        // the order the status pill is following
    private Timeline statusPoll;        // checks that order's status every 5 seconds

    private final List<CartItem> cart = new ArrayList<>();

    @FXML private StackPane overlayRoot;   // NEW: the layer overlays are added to
    @FXML private Label tableBadge;
    @FXML private Label statusPill;
    @FXML private Label categoryTitle;
    @FXML private HBox chipBox;
    @FXML private GridPane menuGrid;
    @FXML private VBox categoryBox;
    @FXML private VBox orderBox;
    @FXML private TextField noteField;
    @FXML private Label countBadge;
    @FXML private Label totalLabel;
    @FXML private Button sendBtn;

    @FXML
    private void initialize() {
        tableBadge.setText(String.format("TABLE %02d", TABLE_NUMBER));
        buildChips();
        showMenu();
        refreshCart();
        loadMenu(true);

        menuPoll = new Timeline(new KeyFrame(Duration.seconds(10), e -> loadMenu(false)));
        menuPoll.setCycleCount(Timeline.INDEFINITE);
        menuPoll.play();
    }

@FXML
private void onCallServer() {

    Thread thread = new Thread(() -> {
        try {
            ApiClient.callServer(TABLE_NUMBER);

            Platform.runLater(() ->
                    toast("Your server has been notified!")
            );

        } catch (Exception e) {
            Platform.runLater(() ->
                    toast("Could not contact the server. Please try again.")
            );
            e.printStackTrace();
        }
    });

    thread.setDaemon(true);
    thread.start();
}

@FXML
private void onSend() {
    if (cart.isEmpty() || sending) return;
    String note = noteField.getText().trim();
    // Turn every basket line into the shared OrderItemDTO the server understands (the Stage 3 method).
    List<OrderItemDTO> lines = cart.stream().map(c -> c.toOrderItem(note)).toList();
    OrderDTO order = OrderDTO.forSubmission(TABLE_NUMBER, lines);

    sending = true;
    sendBtn.setDisable(true);
    sendBtn.setText("Sending...");
    Thread t = new Thread(() -> {
        try {
            OrderDTO saved = ApiClient.submitOrder(order);
            Platform.runLater(() -> {
                sending = false;
                sendBtn.setText("Send Order to Kitchen");
                cart.clear();
                noteField.clear();
                refreshCart();
                showConfirmation(saved.id());
                if (saved.id() != null) trackOrder(saved.id());
            });
        } catch (Exception e) {
            // Keep the basket so the customer loses nothing, and tell them plainly.
            Platform.runLater(() -> {
                sending = false;
                sendBtn.setText("Send Order to Kitchen");
                refreshCart();
                toast("We couldn't send your order. Please call a server.");
            });
        }
    });
    t.setDaemon(true);
    t.start();
}

    @FXML
    private void onClear() {
        cart.clear();
        refreshCart();
    }


    // ---------- Server data ----------

private void loadMenu(boolean initial) {
    Thread t = new Thread(() -> {
        try {
            List<CategoryDTO> cats = new ArrayList<>(ApiClient.fetchCategories());
            cats.sort(Comparator.comparingInt(CategoryDTO::displayOrder));
            List<MenuItemDTO> items = ApiClient.fetchMenu();
            Platform.runLater(() -> {
                if (offline) {
                    offline = false;
                    toast("Back online");
                }
                applyMenu(cats, items);
            });
        } catch (Exception e) {
            Platform.runLater(() -> {
                if (initial) {
                    loadError = "We can't reach the kitchen system. Please call a server.";
                    showMenu();
                } else if (loaded && !offline) {
                    offline = true;            // warn once, not every 10 seconds
                    toast("Connection lost. Retrying...");
                }
            });
        }
    });
    t.setDaemon(true);
    t.start();
}

    private void applyMenu(List<CategoryDTO> cats, List<MenuItemDTO> items) {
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

    // ---------- Dish grid ----------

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
            menuGrid.add(card(list.get(i)), i % 2, i / 2);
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
        custom.setOnAction(e -> openCustomize(d));
        add.setOnAction(e -> {
            if (d.requiresDoneness()) openCustomize(d);
            else addToCart(new CartItem(d, null, List.of(), 1));
        });

        VBox body = new VBox(10, head, desc, new HBox(12, custom, add));
        body.setPadding(new Insets(18, 20, 20, 20));
        VBox card = new VBox(photo, body);
        card.getStyleClass().add("card");
        if (!d.available()) card.getStyleClass().add("card-soldout");
        return card;
    }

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

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(p.widthProperty());
        clip.setHeight(height + 40);
        clip.setArcWidth(32);
        clip.setArcHeight(32);
        p.setClip(clip);
        return p;
    }

    // ---------- Customize screen (NEW in Stage 8) ----------

    private void openCustomize(MenuItemDTO d) {
        // The scrim is the dimmed full-screen layer; the modal sits in its centre.
        StackPane scrim = new StackPane();
        scrim.getStyleClass().add("scrim");
        scrim.setOnMouseClicked(e -> overlayRoot.getChildren().remove(scrim));   // tap outside to close

        StackPane photo = photo(d, 200);
        Button close = new Button("✕");
        close.getStyleClass().add("icon-btn");
        close.setOnAction(e -> overlayRoot.getChildren().remove(scrim));
        StackPane.setAlignment(close, Pos.TOP_RIGHT);
        StackPane.setMargin(close, new Insets(12));
        photo.getChildren().add(close);

        Label name = new Label(d.name());
        name.getStyleClass().add("drawer-title");
        Label desc = new Label(d.description() == null ? "" : d.description());
        desc.getStyleClass().add("desc");
        desc.setWrapText(true);
        VBox body = new VBox(16, name, desc);
        body.setPadding(new Insets(22, 28, 26, 28));

        // Cooking level: only for dishes the server flags with requiresDoneness.
        ToggleGroup levels = new ToggleGroup();
        if (d.requiresDoneness()) {
            Label heading = new Label("Cooking level (required)");
            heading.getStyleClass().add("section-title");
            FlowPane options = new FlowPane(10, 10);
            for (Doneness level : Doneness.values()) {
                ToggleButton b = new ToggleButton(level.getLabel());
                b.getStyleClass().add("chip");
                b.setUserData(level);          // keep the enum itself, not just the text
                b.setToggleGroup(levels);
                options.getChildren().add(b);
            }
            body.getChildren().addAll(heading, options);
        }

        // Paid extras: whatever the server lists for this dish.
        List<CheckBox> extraBoxes = new ArrayList<>();
        if (!d.extras().isEmpty()) {
            Label heading = new Label("Enhancements");
            heading.getStyleClass().add("section-title");
            body.getChildren().add(heading);
            for (ExtraDTO x : d.extras()) {
                CheckBox cb = new CheckBox(x.name() + "    +" + money(x.price()));
                cb.getStyleClass().add("extra-check");
                cb.setUserData(x);
                extraBoxes.add(cb);
                body.getChildren().add(cb);
            }
        }

        // Quantity stepper and the gold button.
        int[] qty = {1};
        Label qtyLabel = new Label("1");
        qtyLabel.getStyleClass().add("qty");
        qtyLabel.setMinWidth(36);
        qtyLabel.setAlignment(Pos.CENTER);
        Button minus = new Button("–");
        minus.getStyleClass().add("stepper-btn");
        Button plus = new Button("+");
        plus.getStyleClass().add("stepper-btn");
        HBox stepper = new HBox(4, minus, qtyLabel, plus);
        stepper.setAlignment(Pos.CENTER);
        Button addBtn = new Button();
        addBtn.getStyleClass().add("cta");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(addBtn, Priority.ALWAYS);

        // One method refreshes the label, the price and whether Add is allowed.
        Runnable update = () -> {
            BigDecimal unit = d.price() == null ? BigDecimal.ZERO : d.price();
            for (CheckBox cb : extraBoxes) {
                if (cb.isSelected()) {
                    BigDecimal extra = ((ExtraDTO) cb.getUserData()).price();
                    if (extra != null) unit = unit.add(extra);
                }
            }
            qtyLabel.setText(String.valueOf(qty[0]));
            addBtn.setText("Add to Order — " + money(unit.multiply(BigDecimal.valueOf(qty[0]))));
            addBtn.setDisable(d.requiresDoneness() && levels.getSelectedToggle() == null);
        };
        extraBoxes.forEach(cb -> cb.setOnAction(e -> update.run()));
        levels.selectedToggleProperty().addListener((obs, old, now) -> update.run());
        minus.setOnAction(e -> { if (qty[0] > 1) { qty[0]--; update.run(); } });
        plus.setOnAction(e -> { qty[0]++; update.run(); });
        addBtn.setOnAction(e -> {
            List<ExtraDTO> chosen = extraBoxes.stream().filter(CheckBox::isSelected)
                    .map(cb -> (ExtraDTO) cb.getUserData()).toList();
            Doneness level = levels.getSelectedToggle() == null
                    ? null : (Doneness) levels.getSelectedToggle().getUserData();
            addToCart(new CartItem(d, level, chosen, qty[0]));
            overlayRoot.getChildren().remove(scrim);
        });
        update.run();

        HBox bar = new HBox(16, stepper, addBtn);
        bar.setAlignment(Pos.CENTER);
        body.getChildren().add(bar);

        VBox modal = new VBox(photo, body);
        modal.getStyleClass().add("modal");
        modal.setMinWidth(720);
        modal.setMaxWidth(720);
        modal.setMaxHeight(Region.USE_PREF_SIZE);
        modal.setOnMouseClicked(Event::consume);      // taps inside the modal must not close it
        scrim.getChildren().add(modal);
        overlayRoot.getChildren().add(scrim);
    }

    // ---------- Order drawer ----------

    private void addToCart(CartItem item) {
        for (CartItem existing : cart) {
            if (existing.sameAs(item)) {
                existing.qtyProperty().set(existing.qty() + item.qty());
                refreshCart();
                return;
            }
        }
        cart.add(item);
        refreshCart();
    }

    private void refreshCart() {
        orderBox.getChildren().clear();
        if (cart.isEmpty()) {
            Label empty = new Label("Your table is waiting.\nAdd a dish to begin.");
            empty.getStyleClass().add("empty-state");
            empty.setWrapText(true);
            empty.setMaxWidth(Double.MAX_VALUE);
            empty.setAlignment(Pos.CENTER);
            orderBox.getChildren().add(empty);
        }
        BigDecimal total = BigDecimal.ZERO;
        int count = 0;
        for (CartItem c : cart) {
            orderBox.getChildren().add(row(c));
            total = total.add(c.linePrice());
            count += c.qty();
        }
        countBadge.setText(String.valueOf(count));
        totalLabel.setText(money(total));
        sendBtn.setDisable(cart.isEmpty() || sending);
    }

    private Node row(CartItem c) {
        Label name = new Label(c.item().name());
        name.getStyleClass().add("row-name");
        name.setWrapText(true);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label price = new Label(money(c.linePrice()));
        price.getStyleClass().add("row-price");

        Label mods = new Label(c.modifiers());
        mods.getStyleClass().add("row-mod");
        mods.setWrapText(true);

        Button minus = new Button("–");
        minus.getStyleClass().add("stepper-btn");
        Label qty = new Label(String.valueOf(c.qty()));
        qty.getStyleClass().add("qty");
        qty.setMinWidth(36);
        qty.setAlignment(Pos.CENTER);
        Button plus = new Button("+");
        plus.getStyleClass().add("stepper-btn");
        minus.setOnAction(e -> {
            if (c.qty() <= 1) cart.remove(c);
            else c.qtyProperty().set(c.qty() - 1);
            refreshCart();
        });
        plus.setOnAction(e -> {
            c.qtyProperty().set(c.qty() + 1);
            refreshCart();
        });
        HBox stepper = new HBox(4, minus, qty, plus);
        stepper.setAlignment(Pos.CENTER_LEFT);

        VBox row = new VBox(6, new HBox(8, name, spacer, price), mods, stepper);
        row.getStyleClass().add("order-row");
        return row;
    }

 // ---------- Order status and confirmation (NEW in Stage 9) ----------

private void trackOrder(long id) {
    if (statusPoll != null) statusPoll.stop();
    trackedOrderId = id;
    statusPill.setText("Order #" + id + " • Pending");
    statusPoll = new Timeline(new KeyFrame(Duration.seconds(5), e -> pollStatus(id)));
    statusPoll.setCycleCount(Timeline.INDEFINITE);
    statusPoll.play();
}

private void pollStatus(long id) {
    Thread t = new Thread(() -> {
        try {
            OrderDTO o = ApiClient.fetchOrder(id);
            Platform.runLater(() -> {
                // Ignore late answers about an order we are no longer following.
                if (!Objects.equals(trackedOrderId, id) || o.status() == null) return;
                statusPill.setText("Order #" + id + " • " + o.status().getLabel());
                if (o.status().isFinal() && statusPoll != null) statusPoll.stop();
            });
        } catch (Exception ignored) {
            // Server unreachable or no such endpoint: keep showing the last known status.
        }
    });
    t.setDaemon(true);
    t.start();
}

private void showConfirmation(Long orderId) {
    StackPane scrim = new StackPane();
    scrim.getStyleClass().add("scrim");
    Label check = new Label("✓");
    check.getStyleClass().add("confirm-check");
    Label title = new Label("Your order has been sent to the kitchen");
    title.getStyleClass().add("drawer-title");
    Label sub = new Label(orderId == null ? "Thank you" : "Order #" + orderId);
    sub.getStyleClass().add("desc");
    Button ok = new Button("Continue browsing");
    ok.getStyleClass().add("btn-primary");
    ok.setPrefWidth(260);
    ok.setOnAction(e -> overlayRoot.getChildren().remove(scrim));

    VBox box = new VBox(16, check, title, sub, ok);
    box.setAlignment(Pos.CENTER);
    box.getStyleClass().add("modal");
    box.setPadding(new Insets(44));
    box.setMaxWidth(620);
    box.setMaxHeight(Region.USE_PREF_SIZE);
    scrim.getChildren().add(box);
    overlayRoot.getChildren().add(scrim);

    // Close itself after 8 seconds, so a table is never left on this screen.
    PauseTransition close = new PauseTransition(Duration.seconds(8));
    close.setOnFinished(e -> overlayRoot.getChildren().remove(scrim));
    close.play();
}

    // ---------- Toast (NEW in Stage 10) ----------

/** A short message that appears at the bottom of the screen and removes itself. */
private void toast(String message) {
    Label l = new Label(message);
    l.getStyleClass().add("toast");
    l.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
    StackPane.setAlignment(l, Pos.BOTTOM_CENTER);
    StackPane.setMargin(l, new Insets(0, 0, 48, 0));
    overlayRoot.getChildren().add(l);
    PauseTransition close = new PauseTransition(Duration.seconds(3));
    close.setOnFinished(e -> overlayRoot.getChildren().remove(l));
    close.play();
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
        return String.format("KSh %,.2f", v == null ? BigDecimal.ZERO : v);
    }

    private static String hex(Color c) {
        return String.format("#%02X%02X%02X", (int) Math.round(c.getRed() * 255),
                (int) Math.round(c.getGreen() * 255), (int) Math.round(c.getBlue() * 255));
    }
}
