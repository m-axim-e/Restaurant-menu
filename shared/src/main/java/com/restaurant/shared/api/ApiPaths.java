package com.restaurant.shared.api;

/** REST endpoints, shared so client and server never disagree on a URL. */
public final class ApiPaths {
    public static final String MENU = "/api/menu";
    public static final String MENU_CATEGORIES = "/api/menu/categories";
    public static final String ORDERS = "/api/orders";
    public static final String SERVICE_CALL = "/api/service/call";

    public static String menuAvailability(long itemId) {
        return MENU + "/" + itemId + "/availability";
    }

    public static String orderStatus(long orderId) {
        return ORDERS + "/" + orderId + "/status";
    }

    private ApiPaths() {
    }
}
