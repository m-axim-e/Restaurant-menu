package com.restaurant.server.menu;

import com.restaurant.shared.dto.MenuItemDTO;

/**
 * Published by MenuService whenever a menu item changes (availability, edit, create).
 * Member 2 listens to this and pushes it to /topic/menu-updates, so the menu code
 * never needs to know anything about WebSockets.
 */
public record MenuItemChangedEvent(MenuItemDTO item) {
}
