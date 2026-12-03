/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.restaurant.service;

import com.restaurant.shared.api.Topics;
import com.restaurant.shared.dto.ServiceNotificationDTO;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.time.format.DateTimeFormatter;

public class ServiceClientApp extends Application {

    private StompSession stompSession;

    private final Label connectionLabel =
            new Label("Connecting to server...");

    private final VBox notificationArea = new VBox(12);

    @Override
    public void start(Stage stage) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #171a1f;");

        root.setTop(buildHeader());

        notificationArea.setPadding(new Insets(25));

        Label emptyLabel = new Label(
                "Waiting for customer calls and ready orders..."
        );
        emptyLabel.setStyle(
                "-fx-text-fill: #9aa1aa; -fx-font-size: 18px;"
        );

        notificationArea.getChildren().add(emptyLabel);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Label heading = new Label("SERVICE NOTIFICATIONS");
        heading.setStyle(
                "-fx-text-fill: white; -fx-font-size: 22px; "
                + "-fx-font-weight: bold;"
        );

        content.getChildren().addAll(heading, notificationArea);

        root.setCenter(content);

        stage.setTitle("Restaurant - Service Staff Dashboard");
        stage.setScene(new Scene(root, 1100, 700));
        stage.setOnCloseRequest(event -> disconnect());
        stage.show();

        connectWebSocket();
    }

    private HBox buildHeader() {

        Label title = new Label("SERVICE STAFF DASHBOARD");
        title.setStyle(
                "-fx-text-fill: white; -fx-font-size: 23px; "
                + "-fx-font-weight: bold;"
        );

        connectionLabel.setStyle(
                "-fx-text-fill: #f1c40f; -fx-font-size: 14px;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(12, title, spacer, connectionLabel);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18));
        header.setStyle("-fx-background-color: #22262d;");

        return header;
    }

    private void connectWebSocket() {

        try {

            WebSocketStompClient client =
                    new WebSocketStompClient(
                            new StandardWebSocketClient()
                    );

            MappingJackson2MessageConverter converter =
                    new MappingJackson2MessageConverter();

            converter.setObjectMapper(
                    com.restaurant.shared.util.Json.mapper()
            );

            client.setMessageConverter(converter);

            client.connectAsync(
                    "ws://localhost:8080" + Topics.WS_ENDPOINT,

                    new StompSessionHandlerAdapter() {

                        @Override
                        public void afterConnected(
                                StompSession session,
                                StompHeaders headers) {

                            stompSession = session;

                            Platform.runLater(() ->
                                    connectionLabel.setText(
                                            "● LIVE / CONNECTED"
                                    )
                            );

                            session.subscribe(
                                    Topics.SERVICE_NOTIFICATIONS,
                                    new NotificationFrameHandler()
                            );
                        }

                        @Override
                        public void handleTransportError(
                                StompSession session,
                                Throwable exception) {

                            Platform.runLater(() ->
                                    connectionLabel.setText(
                                            "● DISCONNECTED"
                                    )
                            );
                        }
                    }
            );

        } catch (Exception exception) {

            connectionLabel.setText(
                    "● WEBSOCKET UNAVAILABLE"
            );

            exception.printStackTrace();
        }
    }

    private class NotificationFrameHandler
            implements org.springframework.messaging.simp.stomp.StompFrameHandler {

        @Override
        public java.lang.reflect.Type getPayloadType(
                StompHeaders headers) {

            return ServiceNotificationDTO.class;
        }

        @Override
        public void handleFrame(
                StompHeaders headers,
                Object payload) {

            ServiceNotificationDTO notification =
                    (ServiceNotificationDTO) payload;

            Platform.runLater(() ->
                    showNotification(notification)
            );
        }
    }

    private void showNotification(
            ServiceNotificationDTO notification) {

        notificationArea.getChildren().clear();

        boolean customerCall =
                "CUSTOMER_CALL".equals(notification.type());

        String accent = customerCall
                ? "#e67e22"
                : "#27ae60";

        String title = customerCall
                ? "CUSTOMER REQUESTING ASSISTANCE"
                : "ORDER READY";

        VBox card = new VBox(14);
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: #252a31;"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: " + accent + ";"
                + "-fx-border-width: 0 0 0 6;"
        );

        Label typeLabel = new Label(title);
        typeLabel.setStyle(
                "-fx-text-fill: " + accent + ";"
                + "-fx-font-size: 17px;"
                + "-fx-font-weight: bold;"
        );

        Label tableLabel = new Label(
                "TABLE " + notification.tableNumber()
        );

        tableLabel.setStyle(
                "-fx-text-fill: white;"
                + "-fx-font-size: 30px;"
                + "-fx-font-weight: bold;"
        );

        Label messageLabel = new Label(notification.message());
        messageLabel.setWrapText(true);
        messageLabel.setStyle(
                "-fx-text-fill: #d8dde4;"
                + "-fx-font-size: 17px;"
        );

        String time = notification.timestamp() == null
                ? "Time unavailable"
                : notification.timestamp().format(
                        DateTimeFormatter.ofPattern(
                                "dd MMM yyyy, HH:mm:ss"
                        )
                );

        Label timeLabel = new Label(time);
        timeLabel.setStyle(
                "-fx-text-fill: #9aa1aa;"
                + "-fx-font-size: 13px;"
        );

        card.getChildren().addAll(
                typeLabel,
                tableLabel,
                messageLabel,
                timeLabel
        );

        notificationArea.getChildren().add(card);
    }

    private void disconnect() {

        if (stompSession != null && stompSession.isConnected()) {
            stompSession.disconnect();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

