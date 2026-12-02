/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.restaurant.server.order;

import com.restaurant.shared.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    List<OrderEntity> findByStatusOrderByCreatedAtAsc(OrderStatus status);

    List<OrderEntity> findByTableNumberOrderByCreatedAtDesc(Integer tableNumber);

    List<OrderEntity> findByStatusNotOrderByCreatedAtAsc(OrderStatus status);

    List<OrderEntity> findAllByOrderByCreatedAtDesc();
}
