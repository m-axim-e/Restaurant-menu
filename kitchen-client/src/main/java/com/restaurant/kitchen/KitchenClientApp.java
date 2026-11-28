package com.restaurant.kitchen;

import com.restaurant.shared.api.ApiPaths;
import com.restaurant.shared.dto.MenuItemDTO;
import com.restaurant.shared.util.Json;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * PLACEHOLDER so the Gradle build runs. Replace with the real application
 * (keep the class name, or update mainClass in this module's build.gradle.kts).
 * It only proves that JavaFX, :shared and the server REST API are wired up.
 */
public class KitchenClientApp extends Application {

    private static final String SERVER = "http://localhost:8080";

    @Override
    public void start(Stage stage) {
        Label label = new Label("Kitchen Display - contacting server...");
        label.setStyle("-fx-font-size: 24px;");
        StackPane root = new StackPane(label);
        root.setAlignment(Pos.CENTER);

        Thread t = new Thread(() -> {
            String text;
            try {
                HttpRequest request = HttpRequest.newBuilder(URI.create(SERVER + ApiPaths.MENU)).GET().build();
                HttpResponse<String> response = HttpClient.newHttpClient()
                        .send(request, HttpResponse.BodyHandlers.ofString());
                List<MenuItemDTO> menu = Json.readList(response.body(), MenuItemDTO.class);
                text = "Kitchen Display - connected. Menu items loaded: " + menu.size();
            } catch (Exception e) {
                text = "Kitchen Display - server not reachable (start :server:bootRun first)";
            }
            String finalText = text;
            Platform.runLater(() -> label.setText(finalText));
        });
        t.setDaemon(true);
        t.start();

        stage.setTitle("Kitchen Display");
        stage.setScene(new Scene(root, 800, 500));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
