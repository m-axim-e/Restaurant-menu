package com.restaurant.shared.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.restaurant.shared.enums.Doneness;

import java.math.BigDecimal;
import java.util.List;

/**
 * One line of an order. name and unitPrice are a snapshot taken at order time,
 * so history stays correct even if the menu changes later.
 */
public record OrderItemDTO(
        Long menuItemId,
        String name,
        int quantity,
        BigDecimal unitPrice,
        Doneness doneness,
        List<ExtraDTO> extras,
        String specialInstructions) {

    public OrderItemDTO {
        extras = extras == null ? List.of() : List.copyOf(extras);
    }

    /** (unit price + extras) x quantity. */
    @JsonIgnore
    public BigDecimal lineTotal() {
        BigDecimal perUnit = unitPrice == null ? BigDecimal.ZERO : unitPrice;
        for (ExtraDTO e : extras) {
            if (e.price() != null) {
                perUnit = perUnit.add(e.price());
            }
        }
        return perUnit.multiply(BigDecimal.valueOf(quantity));
    }
}
