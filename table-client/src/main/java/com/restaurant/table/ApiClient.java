/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.restaurant.table;

import com.restaurant.shared.api.ApiPaths;
import com.restaurant.shared.dto.CategoryDTO;
import com.restaurant.shared.dto.MenuItemDTO;
import com.restaurant.shared.util.Json;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public final class ApiClient {
    public static final String SERVER = "http://localhost:8080";

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4)).build();

    private ApiClient() { }

    private static String get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(SERVER + path))
                .timeout(Duration.ofSeconds(6)).GET().build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() / 100 != 2) {
            throw new IOException("Server returned " + response.statusCode());
        }
        return response.body();
    }

    public static List<MenuItemDTO> fetchMenu() throws IOException, InterruptedException {
        return Json.readList(get(ApiPaths.MENU), MenuItemDTO.class);
    }

    public static List<CategoryDTO> fetchCategories() throws IOException, InterruptedException {
        return Json.readList(get(ApiPaths.MENU_CATEGORIES), CategoryDTO.class);
    }
}