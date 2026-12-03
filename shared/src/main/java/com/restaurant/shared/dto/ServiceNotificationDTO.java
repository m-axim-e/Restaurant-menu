/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.restaurant.shared.dto;

import java.time.LocalDateTime;

public record ServiceNotificationDTO(
        String type,
        Long orderId,
        Integer tableNumber,
        String message,
        LocalDateTime timestamp
) {
}

