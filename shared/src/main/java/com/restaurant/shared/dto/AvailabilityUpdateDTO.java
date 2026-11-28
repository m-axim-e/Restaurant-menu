package com.restaurant.shared.dto;

/** Body of PATCH /api/menu/{id}/availability. */
public record AvailabilityUpdateDTO(boolean available) {
}
