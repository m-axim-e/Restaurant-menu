
package com.restaurant.server.order;

import com.restaurant.shared.api.Topics;
import com.restaurant.shared.dto.OrderDTO;
import com.restaurant.shared.dto.OrderItemDTO;
import com.restaurant.shared.enums.OrderStatus;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.restaurant.shared.dto.ServiceNotificationDTO;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final SimpMessagingTemplate messagingTemplate;

    public OrderService(OrderRepository orderRepository,
                        OrderMapper orderMapper,
                        SimpMessagingTemplate messagingTemplate) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public OrderDTO createOrder(OrderDTO request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order must contain at least one item"
            );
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

        // Send new order to the kitchen
        messagingTemplate.convertAndSend(
                Topics.KITCHEN_ORDERS,
                createdDto
        );

        return createdDto;
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrders(
            OrderStatus status,
            Integer tableNumber,
            boolean activeOnly) {

        List<OrderEntity> orders;

        if (status != null) {
            orders = orderRepository.findByStatusOrderByCreatedAtAsc(status);
        } else if (tableNumber != null) {
            orders = orderRepository.findByTableNumberOrderByCreatedAtDesc(tableNumber);
        } else if (activeOnly) {
            orders = orderRepository.findByStatusNotOrderByCreatedAtAsc(
                    OrderStatus.COMPLETED
            );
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
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found: " + id
                ));

        return orderMapper.toDTO(order);
    }

    
@Transactional
public OrderDTO updateOrderStatus(Long id, OrderStatus newStatus) {

    if (newStatus == null) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Status is required"
        );
    }

    // Find the existing order
    OrderEntity order = orderRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found: " + id
            ));

    // Remember the previous status
    OrderStatus previousStatus = order.getStatus();

    // Update the order
    order.setStatus(newStatus);
    order.setUpdatedAt(LocalDateTime.now());

    OrderEntity saved = orderRepository.save(order);
    OrderDTO updatedDto = orderMapper.toDTO(saved);

    // Notify service staff when food is ready
    if (newStatus == OrderStatus.READY
            && previousStatus != OrderStatus.READY) {

        ServiceNotificationDTO notification =
                new ServiceNotificationDTO(
                        "ORDER_READY",
                        saved.getId(),
                        saved.getTableNumber(),
                        "Order #" + saved.getId()
                                + " is ready for Table "
                                + saved.getTableNumber(),
                        LocalDateTime.now()
                );

        messagingTemplate.convertAndSend(
                Topics.SERVICE_NOTIFICATIONS,
                notification
        );
    }

    // Update the kitchen
    messagingTemplate.convertAndSend(
            Topics.KITCHEN_ORDERS,
            updatedDto
    );

    // Notify the table that placed the order
    messagingTemplate.convertAndSend(
            Topics.table(saved.getTableNumber()),
            updatedDto
    );

    return updatedDto;
}

}
