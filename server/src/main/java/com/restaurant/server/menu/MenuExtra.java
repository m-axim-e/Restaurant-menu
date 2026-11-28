package com.restaurant.server.menu;

import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

/** A paid add-on offered with a menu item (stored in table menu_item_extras). */
@Embeddable
public class MenuExtra {

    private String name;
    private BigDecimal price;

    protected MenuExtra() {
    }

    public MenuExtra(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
    }

    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
}
