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

    /**
     * Full URL for a menu image. imageUrl may be a path on our server
     * ("/images/ribeye.jpg") or a full external link ("https://...").
     */
    public static String imageUrl(String serverBaseUrl, String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return null;
        }
        return imageUrl.startsWith("http://") || imageUrl.startsWith("https://")
                ? imageUrl
                : serverBaseUrl + imageUrl;
    }

    private ApiPaths() {
    }
}