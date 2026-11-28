package com.restaurant.server.menu;

import com.restaurant.shared.dto.CategoryDTO;
import com.restaurant.shared.dto.ExtraDTO;
import com.restaurant.shared.dto.MenuItemDTO;

public final class MenuMapper {

    public static MenuItemDTO toDto(MenuItem m) {
        return new MenuItemDTO(
                m.getId(),
                m.getName(),
                m.getDescription(),
                m.getPrice(),
                m.getCategory().getId(),
                m.getCategory().getName(),
                m.getImageUrl(),
                m.isAvailable(),
                m.isRequiresDoneness(),
                m.getExtras().stream()
                        .map(e -> new ExtraDTO(e.getName(), e.getPrice()))
                        .toList());
    }

    public static CategoryDTO toDto(Category c) {
        return new CategoryDTO(c.getId(), c.getName(), c.getDisplayOrder());
    }

    private MenuMapper() {
    }
}
