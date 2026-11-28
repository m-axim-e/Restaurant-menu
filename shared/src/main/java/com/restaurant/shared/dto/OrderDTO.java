package com.restaurant.shared.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.restaurant.shared.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * An order. Used both as the request body of POST /api/orders (id, status,
 * total and timestamps are null and filled in by the server) and as the
 * response / WebSocket payload.
 */
public record OrderDTO(
        Long id,
        int tableNumber,
        OrderStatus status,
        List<OrderItemDTO> items,
        BigDecimal total,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public OrderDTO {
        items = items == null ? List.of() : List.copyOf(items);
    }

    /** Convenience for the table client when submitting a new order. */
    public static OrderDTO forSubmission(int tableNumber, List<OrderItemDTO> items) {
        return new OrderDTO(null, tableNumber, null, items, null, null, null);
    }

    @JsonIgnore
    public BigDecimal calculateTotal() {
        return items.stream()
                .map(OrderItemDTO::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
