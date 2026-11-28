package com.restaurant.shared.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * A dish on the menu.
 *
 * @param imageUrl         path relative to the server, e.g. "/images/ribeye.png"
 *                         (prefix with http://host:8080 to load it)
 * @param available        false = sold out
 * @param requiresDoneness true for steaks/burgers: the customer must pick a Doneness
 * @param extras           optional paid add-ons offered for this dish
 */
public record MenuItemDTO(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Long categoryId,
        String categoryName,
        String imageUrl,
        boolean available,
        boolean requiresDoneness,
        List<ExtraDTO> extras) {

    public MenuItemDTO {
        extras = extras == null ? List.of() : List.copyOf(extras);
    }
}
