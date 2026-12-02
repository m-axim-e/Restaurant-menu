
package com.restaurant.server.order;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.shared.dto.OrderDTO;
import com.restaurant.shared.dto.OrderItemDTO;
import com.restaurant.shared.dto.ExtraDTO;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class OrderMapper {

    private final ObjectMapper objectMapper;

    public OrderMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public OrderItemEntity toItemEntity(OrderItemDTO dto) {
        OrderItemEntity item = new OrderItemEntity();

        item.setMenuItemId(dto.menuItemId());
        item.setName(dto.name());
        item.setQuantity(dto.quantity());
        item.setUnitPrice(dto.unitPrice());
        item.setDoneness(dto.doneness());
        item.setSpecialInstructions(dto.specialInstructions());

        try {
            item.setExtrasJson(objectMapper.writeValueAsString(dto.extras()));
        } catch (IOException e) {
            throw new IllegalStateException("Could not save order extras", e);
        }

        return item;
    }

    public OrderDTO toDTO(OrderEntity entity) {
        return new OrderDTO(
                entity.getId(),
                entity.getTableNumber(),
                entity.getStatus(),
                entity.getItems().stream()
                        .map(this::toItemDTO)
                        .toList(),
                entity.getTotal(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private OrderItemDTO toItemDTO(OrderItemEntity entity) {
        List<ExtraDTO> extras;

        try {
            String json = entity.getExtrasJson();
            extras = (json == null || json.isBlank())
                    ? List.of()
                    : objectMapper.readValue(
                            json,
                            new TypeReference<List<ExtraDTO>>() {}
                    );
        } catch (IOException e) {
            throw new IllegalStateException("Could not read order extras", e);
        }

        return new OrderItemDTO(
                entity.getMenuItemId(),
                entity.getName(),
                entity.getQuantity(),
                entity.getUnitPrice(),
                entity.getDoneness(),
                extras,
                entity.getSpecialInstructions()
        );
    }
}
