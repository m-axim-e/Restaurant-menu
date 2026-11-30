/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.restaurant.table;

import com.restaurant.shared.dto.ExtraDTO;
import com.restaurant.shared.dto.MenuItemDTO;
import com.restaurant.shared.dto.OrderItemDTO;
import com.restaurant.shared.enums.Doneness;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** One line in the customer's basket, before it is sent to the server. */
public class CartItem {
    private final MenuItemDTO item;
    private final Doneness doneness;
    private final List<ExtraDTO> extras;
    private final IntegerProperty qty = new SimpleIntegerProperty(1);

    public CartItem(MenuItemDTO item, Doneness doneness, List<ExtraDTO> extras, int qty) {
        this.item = item;
        this.doneness = doneness;
        this.extras = new ArrayList<>(extras);
        this.qty.set(qty);
    }

    public MenuItemDTO item() { return item; }
    public IntegerProperty qtyProperty() { return qty; }
    public int qty() { return qty.get(); }

    public BigDecimal unitPrice() {
        BigDecimal p = item.price() == null ? BigDecimal.ZERO : item.price();
        for (ExtraDTO e : extras) {
            if (e.price() != null) p = p.add(e.price());
        }
        return p;
    }

    public BigDecimal linePrice() {
        return unitPrice().multiply(BigDecimal.valueOf(qty()));
    }

    public boolean sameAs(CartItem o) {
        return Objects.equals(item.id(), o.item.id())
                && doneness == o.doneness && extras.equals(o.extras);
    }

    public String modifiers() {
        List<String> parts = new ArrayList<>();
        if (doneness != null) parts.add(doneness.getLabel());
        extras.forEach(e -> parts.add(e.name()));
        return parts.isEmpty() ? "Standard" : String.join(", ", parts);
    }

    public OrderItemDTO toOrderItem(String note) {
        return new OrderItemDTO(item.id(), item.name(), qty(), item.price(), doneness, extras,
                note == null || note.isBlank() ? null : note);
    }
}