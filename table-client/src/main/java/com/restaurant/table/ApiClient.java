package com.restaurant.table;

import com.restaurant.shared.api.ApiPaths;
import com.restaurant.shared.dto.CategoryDTO;
import com.restaurant.shared.dto.MenuItemDTO;
import com.restaurant.shared.dto.OrderDTO;
import com.restaurant.shared.dto.ServiceCallDTO;
import com.restaurant.shared.util.Json;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/** All communication with the server's REST API lives here. */
public final class ApiClient {
    public static final String SERVER = "http://localhost:8080";

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4)).build();

    private ApiClient() { }

    /** Sends a request and returns the body, turning any non-2xx status into an exception. */
    private static String send(HttpRequest request) throws IOException, InterruptedException {
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() / 100 != 2) {
            throw new IOException("Server returned " + response.statusCode());
        }
        return response.body();
    }

    private static String get(String path) throws IOException, InterruptedException {
        return send(HttpRequest.newBuilder(URI.create(SERVER + path))
                .timeout(Duration.ofSeconds(6)).GET().build());
    }

    public static List<MenuItemDTO> fetchMenu() throws IOException, InterruptedException {
        return Json.readList(get(ApiPaths.MENU), MenuItemDTO.class);
    }

    public static List<CategoryDTO> fetchCategories() throws IOException, InterruptedException {
        return Json.readList(get(ApiPaths.MENU_CATEGORIES), CategoryDTO.class);
    }

    // NEW in Stage 9: POST the order as JSON; the server answers with the saved order (including its id)
    public static OrderDTO submitOrder(OrderDTO order) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(SERVER + ApiPaths.ORDERS))
                .timeout(Duration.ofSeconds(8))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(Json.write(order)))
                .build();
        return Json.read(send(request), OrderDTO.class);
    }
    
    public static void callServer(int tableNumber)
        throws IOException, InterruptedException {

    ServiceCallDTO requestBody = new ServiceCallDTO(tableNumber);

    HttpRequest request = HttpRequest.newBuilder(
            URI.create(SERVER + ApiPaths.SERVICE_CALL))
            .timeout(Duration.ofSeconds(8))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(
                    Json.write(requestBody)))
            .build();

    send(request);
    }

    // NEW in Stage 9: read one order back, to see its current status
    public static OrderDTO fetchOrder(long id) throws IOException, InterruptedException {
        return Json.read(get(ApiPaths.ORDERS + "/" + id), OrderDTO.class);
    }
}
