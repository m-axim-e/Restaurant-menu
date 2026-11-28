package com.restaurant.shared.dto;

import com.restaurant.shared.enums.OrderStatus;

/** Body of PATCH /api/orders/{id}/status. */
public record StatusUpdateDTO(OrderStatus status) {
}
