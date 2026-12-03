/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.restaurant.server.service;

import com.restaurant.shared.api.ApiPaths;
import com.restaurant.shared.api.Topics;
import com.restaurant.shared.dto.ServiceCallDTO;
import com.restaurant.shared.dto.ServiceNotificationDTO;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
public class ServiceCallController {

    private final SimpMessagingTemplate messagingTemplate;

    public ServiceCallController(
            SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping(ApiPaths.SERVICE_CALL)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void callServer(@RequestBody ServiceCallDTO request) {

        if (request == null || request.tableNumber() == null
                || request.tableNumber() <= 0) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid table number is required"
            );
        }

        ServiceNotificationDTO notification =
                new ServiceNotificationDTO(
                        "CUSTOMER_CALL",
                        null,
                        request.tableNumber(),
                        "Customer at Table " + request.tableNumber()
                                + " is requesting assistance",
                        LocalDateTime.now()
                );

        messagingTemplate.convertAndSend(
                Topics.SERVICE_NOTIFICATIONS,
                notification
        );
    }
}

