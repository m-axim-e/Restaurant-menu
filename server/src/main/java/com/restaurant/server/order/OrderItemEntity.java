package com.restaurant.server.order;

import com.restaurant.shared.enums.Doneness;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private OrderEntity order;

    private Long menuItemId;
    private String name;
    private int quantity;
    private BigDecimal unitPrice;

    @Enumerated(EnumType.STRING)
    private Doneness doneness;

    @Column(columnDefinition = "TEXT")
    private String extrasJson;

    private String specialInstructions;

    public OrderItemEntity() {
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public OrderEntity getOrder() { return order; }
    public void setOrder(OrderEntity order) { this.order = order; }

    public Long getMenuItemId() { return menuItemId; }
    public void setMenuItemId(Long menuItemId) { this.menuItemId = menuItemId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public Doneness getDoneness() { return doneness; }
    public void setDoneness(Doneness doneness) { this.doneness = doneness; }

    public String getExtrasJson() { return extrasJson; }
    public void setExtrasJson(String extrasJson) { this.extrasJson = extrasJson; }

    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String specialInstructions) { this.specialInstructions = specialInstructions; }
}
