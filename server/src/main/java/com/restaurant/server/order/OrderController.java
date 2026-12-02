/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.restaurant.server.order;

import com.restaurant.shared.dto.OrderDTO;
import com.restaurant.shared.dto.StatusUpdateDTO;
import com.restaurant.shared.enums.OrderStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** POST /api/orders -> Submit a new customer order */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDTO createOrder(@RequestBody OrderDTO request) {
        return orderService.createOrder(request);
    }

    /**
     * GET /api/orders                -> Full order history (newest first)
     * GET /api/orders?activeOnly=true -> Active kitchen orders (not COMPLETED)
     * GET /api/orders?status=PENDING  -> Orders filtered by status
     * GET /api/orders?tableNumber=5   -> Order history for a specific table
     */
    @GetMapping
    public List<OrderDTO> getOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) Integer tableNumber,
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return orderService.getOrders(status, tableNumber, activeOnly);
    }

    /** GET /api/orders/{id} -> Single order details */
    @GetMapping("/{id}")
    public OrderDTO getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id);
    }

    /** PATCH /api/orders/{id}/status -> Update order status (body: {"status": "PREPARING"}) */
    @PatchMapping("/{id}/status")
    public OrderDTO updateOrderStatus(@PathVariable Long id, @RequestBody StatusUpdateDTO body) {
        return orderService.updateOrderStatus(id, body.status());
    }
}

