package com.restaurant.shared.dto;

import java.math.BigDecimal;

/** A paid add-on (extra topping / additional ingredient), e.g. "Bacon" +2.50. */
public record ExtraDTO(String name, BigDecimal price) {
}
