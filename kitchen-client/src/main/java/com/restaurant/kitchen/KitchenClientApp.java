package com.restaurant.kitchen;

import com.restaurant.shared.api.ApiPaths;
import com.restaurant.shared.api.Topics;
import com.restaurant.shared.dto.AvailabilityUpdateDTO;
import com.restaurant.shared.dto.MenuItemDTO;
import com.restaurant.shared.dto.OrderDTO;
import com.restaurant.shared.dto.StatusUpdateDTO;
import com.restaurant.shared.enums.OrderStatus;
import com.restaurant.shared.util.Json;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration as JavaDuration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

/** Kitchen Display System for restaurant staff. */
public class KitchenClientApp extends Application {

    private static final String SERVER = "http://localhost:8080";
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    private final Map<Long, OrderDTO> orders = new HashMap<>();
    private final Map<Long, MenuItemDTO> menu = new HashMap<>();

    private final FlowPane orderLane = new FlowPane();
    private final FlowPane menuLane = new FlowPane();
    private final Label connectionLabel = new Label("Connecting...");

    private StompSession stompSession;

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #171a1f;");

        root.setTop(buildHeader());

        ToggleGroup viewGroup = new ToggleGroup();
        ToggleButton ordersButton = toggleButton("ORDERS", true, viewGroup);
        ToggleButton availabilityButton = toggleButton("MENU AVAILABILITY", false, viewGroup);

        HBox navigation = new HBox(8, ordersButton, availabilityButton);
        navigation.setAlignment(Pos.CENTER_LEFT);
        navigation.setPadding(new Insets(10, 18, 10, 18));

        ScrollPane orderScroll = scroll(orderLane);
        ScrollPane menuScroll = scroll(menuLane);
        BorderPane content = new BorderPane();
        content.setTop(navigation);
        content.setCenter(orderScroll);

        ordersButton.setOnAction(event -> content.setCenter(orderScroll));
        availabilityButton.setOnAction(event -> content.setCenter(menuScroll));
        root.setCenter(content);

        stage.setTitle("Kitchen Display");
        stage.setScene(new Scene(root, 1280, 800));
        stage.setFullScreen(false);
        stage.setOnCloseRequest(event -> disconnect());
        stage.show();

        refreshMenu();
        refreshOrders();
        connectWebSocket();

        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), event -> Platform.runLater(this::renderOrders)));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
    }

    private HBox buildHeader() {
        Label title = new Label("KITCHEN DISPLAY");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        connectionLabel.setStyle("-fx-text-fill: #d8dde4; -fx-font-size: 13px;");

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 18, 14, 18));
        header.setStyle("-fx-background-color: #22262d;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(title, spacer, connectionLabel);
        return header;
    }

    private ToggleButton toggleButton(String text, boolean selected, ToggleGroup group) {
        ToggleButton button = new ToggleButton(text);
        button.setToggleGroup(group);
        button.setSelected(selected);
        button.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 8 16;");
        return button;
    }

    private ScrollPane scroll(FlowPane pane) {
        pane.setPadding(new Insets(12));
        pane.setHgap(12);
        pane.setVgap(12);
        ScrollPane scrollPane = new ScrollPane(pane);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #171a1f; -fx-background-color: #171a1f;");
        return scrollPane;
    }

    private void connectWebSocket() {
        try {
            WebSocketStompClient client = new WebSocketStompClient(new StandardWebSocketClient());
            MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
            converter.setObjectMapper(com.restaurant.shared.util.Json.mapper());
            client.setMessageConverter(converter);

            client.connectAsync("ws://localhost:8080" + Topics.WS_ENDPOINT,
                            new StompSessionHandlerAdapter() {
                                @Override
                                public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                    stompSession = session;
                                    Platform.runLater(() -> connectionLabel.setText("● Live / Connected"));

                                    session.subscribe(Topics.KITCHEN_ORDERS, new StompFrameHandler<>(OrderDTO.class, KitchenClientApp.this::acceptOrder));
                                    session.subscribe(Topics.MENU_UPDATES, new StompFrameHandler<>(MenuItemDTO.class, KitchenClientApp.this::acceptMenuUpdate));
                                }

                                @Override
                                public void handleTransportError(org.springframework.messaging.simp.stomp.StompSession session,
                                                                 Throwable exception) {
                                    Platform.runLater(() -> connectionLabel.setText("● Disconnected"));
                                }
                            });
        } catch (Exception exception) {
            connectionLabel.setText("● WebSocket unavailable");
        }
    }

    private <T> org.springframework.messaging.simp.stomp.StompFrameHandler stompFrameHandler(Class<T> type,
                                                                                             java.util.function.Consumer<T> consumer) {
        return new StompFrameHandler<>(type, consumer);
    }

    private static class StompFrameHandler<T> implements org.springframework.messaging.simp.stomp.StompFrameHandler {
        private final Class<T> type;
        private final java.util.function.Consumer<T> consumer;

        StompFrameHandler(Class<T> type, java.util.function.Consumer<T> consumer) {
            this.type = type;
            this.consumer = consumer;
        }

        @Override
        public java.lang.reflect.Type getPayloadType(org.springframework.messaging.simp.stomp.StompHeaders headers) {
            return type;
        }

        @Override
        public void handleFrame(org.springframework.messaging.simp.stomp.StompHeaders headers, Object payload) {
            consumer.accept(type.cast(payload));
        }
    }

    private void acceptOrder(OrderDTO order) {
        if (order == null || order.id() == null) {
            return;
        }
        Platform.runLater(() -> {
            orders.put(order.id(), order);
            renderOrders();
            if (order.status() == OrderStatus.PENDING) {
                playAlert();
            }
        });
    }

    private void acceptMenuUpdate(MenuItemDTO item) {
        if (item == null || item.id() == null) {
            return;
        }
        Platform.runLater(() -> {
            menu.put(item.id(), item);
            renderMenu();
        });
    }

    private void refreshOrders() {
        getAsync(ApiPaths.ORDERS, body -> {
            List<OrderDTO> loaded = Json.readList(body, OrderDTO.class);
            Platform.runLater(() -> {
                orders.clear();
                for (OrderDTO order : loaded) {
                    orders.put(order.id(), order);
                }
                renderOrders();
            });
        }, () -> Platform.runLater(() -> connectionLabel.setText("● REST unavailable")));
    }

    private void refreshMenu() {
        getAsync(ApiPaths.MENU, body -> {
            List<MenuItemDTO> loaded = Json.readList(body, MenuItemDTO.class);
            Platform.runLater(() -> {
                menu.clear();
                for (MenuItemDTO item : loaded) {
                    menu.put(item.id(), item);
                }
                renderMenu();
            });
        }, () -> { });
    }

    private void renderOrders() {
        orderLane.getChildren().clear();
        orders.values().stream()
                .filter(order -> order.status() != null && order.status() != OrderStatus.COMPLETED)
                .sorted(Comparator.comparing(OrderDTO::createdAt,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .forEach(order -> orderLane.getChildren().add(orderCard(order)));

        if (orderLane.getChildren().isEmpty()) {
            Label empty = new Label("No active orders");
            empty.setStyle("-fx-text-fill: #9aa1aa; -fx-font-size: 18px;");
            orderLane.getChildren().add(empty);
        }
    }

    private VBox orderCard(OrderDTO order) {
        String accent = switch (order.status()) {
            case PENDING -> "#f39c12";
            case PREPARING -> "#3498db";
            case READY -> "#27ae60";
            default -> "#95a5a6";
        };

        VBox card = new VBox(10);
        card.setPrefWidth(340);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: #252a31; -fx-background-radius: 8; "
                + "-fx-border-color: " + accent + "; -fx-border-width: 0 0 0 5;");

        HBox heading = new HBox(8);
        Label table = new Label("TABLE " + order.tableNumber());
        table.setStyle("-fx-text-fill: white; -fx-font-size: 19px; -fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label elapsed = new Label(elapsedText(order.createdAt()));
        elapsed.setStyle("-fx-text-fill: " + accent + "; -fx-font-size: 15px; -fx-font-weight: bold;");
        heading.getChildren().addAll(table, spacer, elapsed);

        Label status = new Label(order.status() == null ? "PENDING" : order.status().getLabel().toUpperCase());
        status.setStyle("-fx-text-fill: " + accent + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        VBox items = new VBox(6);
        if (order.items() != null) {
            order.items().forEach(item -> {
                Label name = new Label(item.quantity() + " × " + item.name());
                name.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");
                items.getChildren().add(name);

                if (item.doneness() != null) {
                    Label doneness = new Label("  " + item.doneness().getLabel());
                    doneness.setStyle("-fx-text-fill: #d0d6dd; -fx-font-size: 13px;");
                    items.getChildren().add(doneness);
                }
                if (item.extras() != null && !item.extras().isEmpty()) {
                    String extraNames = item.extras().stream()
                            .map(extra -> extra.name())
                            .reduce((a, b) -> a + ", " + b)
                            .orElse("");
                    Label extras = new Label("  Extras: " + extraNames);
                    extras.setStyle("-fx-text-fill: #d0d6dd; -fx-font-size: 13px;");
                    items.getChildren().add(extras);
                }
                if (item.specialInstructions() != null && !item.specialInstructions().isBlank()) {
                    Label instructions = new Label("  Note: " + item.specialInstructions());
                    instructions.setStyle("-fx-text-fill: #f1c40f; -fx-font-size: 13px;");
                    items.getChildren().add(instructions);
                }
            });
        }

        HBox actions = new HBox(8);
        Button advance = new Button(nextButtonText(order.status()));
        advance.setDisable(order.status() == null || order.status() == OrderStatus.COMPLETED);
        advance.setStyle("-fx-font-weight: bold; -fx-padding: 8 12;");
        advance.setOnAction(event -> advanceOrder(order));

        Button complete = new Button("BUMP / COMPLETED");
        complete.setStyle("-fx-font-weight: bold; -fx-padding: 8 12; -fx-background-color: #c0392b; -fx-text-fill: white;");
        complete.setDisable(order.status() == null || order.status() == OrderStatus.COMPLETED);
        complete.setOnAction(event -> updateOrderStatus(order, OrderStatus.COMPLETED));
        actions.getChildren().addAll(advance, complete);

        card.getChildren().addAll(heading, status, items, actions);
        return card;
    }

    private String nextButtonText(OrderStatus status) {
        if (status == null) return "START PREPARING";
        return switch (status) {
            case PENDING -> "START PREPARING";
            case PREPARING -> "MARK READY";
            case READY -> "COMPLETE";
            case COMPLETED -> "COMPLETED";
        };
    }

    private void advanceOrder(OrderDTO order) {
        OrderStatus current = order.status() == null ? OrderStatus.PENDING : order.status();
        updateOrderStatus(order, current.next());
    }

    private void updateOrderStatus(OrderDTO order, OrderStatus status) {
        patchJson(ApiPaths.orderStatus(order.id()), new StatusUpdateDTO(status), response -> {
            try {
                OrderDTO updated = Json.read(response, OrderDTO.class);
                acceptOrder(updated);
            } catch (Exception exception) {
                refreshOrders();
            }
        });
    }

    private void renderMenu() {
        menuLane.getChildren().clear();
        menu.values().stream()
                .sorted(Comparator.comparing(MenuItemDTO::name, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .forEach(item -> menuLane.getChildren().add(menuCard(item)));

        if (menuLane.getChildren().isEmpty()) {
            Label empty = new Label("No menu items loaded");
            empty.setStyle("-fx-text-fill: #9aa1aa; -fx-font-size: 18px;");
            menuLane.getChildren().add(empty);
        }
    }

    private VBox menuCard(MenuItemDTO item) {
        VBox card = new VBox(8);
        card.setPrefWidth(270);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: #252a31; -fx-background-radius: 8;");

        Label name = new Label(item.name());
        name.setWrapText(true);
        name.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Label state = new Label(item.available() ? "AVAILABLE" : "SOLD OUT");
        state.setStyle(item.available()
                ? "-fx-text-fill: #2ecc71; -fx-font-weight: bold;"
                : "-fx-text-fill: #e74c3c; -fx-font-weight: bold;");

        Button toggle = new Button(item.available() ? "Mark sold out" : "Mark available");
        toggle.setMaxWidth(Double.MAX_VALUE);
        toggle.setStyle("-fx-font-weight: bold;");
        toggle.setOnAction(event -> setAvailability(item));

        card.getChildren().addAll(name, state, toggle);
        return card;
    }

    private void setAvailability(MenuItemDTO item) {
        boolean available = !item.available();
        patchJson(ApiPaths.menuAvailability(item.id()), new AvailabilityUpdateDTO(available), response -> {
            try {
                MenuItemDTO updated = Json.read(response, MenuItemDTO.class);
                acceptMenuUpdate(updated);
            } catch (Exception exception) {
                refreshMenu();
            }
        });
    }

    private String elapsedText(LocalDateTime createdAt) {
        if (createdAt == null) return "--:--";
        long seconds = Math.max(0, JavaDuration.between(createdAt, LocalDateTime.now()).toSeconds());
        long minutes = seconds / 60;
        long remaining = seconds % 60;
        return String.format("%02d:%02d", minutes, remaining);
    }

    private void playAlert() {
        try {
            AudioClip clip = new AudioClip(getClass().getResource("/audio/new-order.wav").toExternalForm());
            clip.play();
        } catch (Exception ignored) {
            // Audio is optional; the feature is enabled when a bundled alert file is present.
        }
    }

    private void getAsync(String path, java.util.function.Consumer<String> success,
                          Runnable failure) {
        Thread thread = new Thread(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder(URI.create(SERVER + path)).GET().build();
                HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    success.accept(response.body());
                } else {
                    failure.run();
                }
            } catch (Exception exception) {
                failure.run();
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void patchJson(String path, Object body, java.util.function.Consumer<String> success) {
        Thread thread = new Thread(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder(URI.create(SERVER + path))
                        .header("Content-Type", "application/json")
                        .method("PATCH", HttpRequest.BodyPublishers.ofString(Json.write(body)))
                        .build();
                HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    success.accept(response.body());
                }
            } catch (Exception exception) {
                Platform.runLater(() -> connectionLabel.setText("● Update failed"));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void disconnect() {
        if (stompSession != null) {
            stompSession.disconnect();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
