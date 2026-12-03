
package com.restaurant.shared.api;

/** WebSocket (STOMP) endpoint and topic names. */
public final class Topics {

    /** STOMP handshake endpoint: ws://host:8080/ws */
    public static final String WS_ENDPOINT = "/ws";

    public static final String KITCHEN_ORDERS = "/topic/kitchen-orders";

    public static final String MENU_UPDATES = "/topic/menu-updates";

    /** Service staff notifications */
    public static final String SERVICE_NOTIFICATIONS =
            "/topic/service-notifications";

    /** Per-table topic, e.g. /topic/table-7 */
    public static String table(int tableNumber) {
        return "/topic/table-" + tableNumber;
    }

    private Topics() {
    }
}
