/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.restaurant.server.order;

import com.restaurant.shared.dto.OrderDTO;
import com.restaurant.shared.dto.OrderItemDTO;
import com.restaurant.shared.enums.OrderStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    public OrderService(OrderRepository orderRepository, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
    }

    @Transactional
    public OrderDTO createOrder(OrderDTO request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order must contain at least one item");
        }

        LocalDateTime now = LocalDateTime.now();

        OrderEntity order = new OrderEntity();
        order.setTableNumber(request.tableNumber());
        order.setStatus(OrderStatus.PENDING);
        order.setTotal(request.calculateTotal());
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        for (OrderItemDTO itemDTO : request.items()) {
            order.addItem(orderMapper.toItemEntity(itemDTO));
        }

        OrderEntity saved = orderRepository.save(order);
        OrderDTO createdDto = orderMapper.toDTO(saved);

        // TODO (Part B): Broadcast createdDto to /topic/kitchen-orders
        return createdDto;
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrders(OrderStatus status, Integer tableNumber, boolean activeOnly) {
        List<OrderEntity> orders;

        if (status != null) {
            orders = orderRepository.findByStatusOrderByCreatedAtAsc(status);
        } else if (tableNumber != null) {
            orders = orderRepository.findByTableNumberOrderByCreatedAtDesc(tableNumber);
        } else if (activeOnly) {
            orders = orderRepository.findByStatusNotOrderByCreatedAtAsc(OrderStatus.COMPLETED);
        } else {
            orders = orderRepository.findAllByOrderByCreatedAtDesc();
        }

        return orders.stream()
                .map(orderMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id));
        return orderMapper.toDTO(order);
    }

    @Transactional
    public OrderDTO updateOrderStatus(Long id, OrderStatus newStatus) {
        if (newStatus == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status is required");
        }

        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id));

        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());

        OrderEntity saved = orderRepository.save(order);
        OrderDTO updatedDto = orderMapper.toDTO(saved);

        // TODO (Part B): Broadcast updatedDto to /topic/kitchen-orders and /topic/table-{tableNumber}
        return updatedDto;
    }
}
