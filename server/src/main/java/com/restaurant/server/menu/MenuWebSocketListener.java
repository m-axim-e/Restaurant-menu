
package com.restaurant.server.menu;

import com.restaurant.shared.api.Topics;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class MenuWebSocketListener {

    private final SimpMessagingTemplate messagingTemplate;

    public MenuWebSocketListener(
            SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMenuItemChanged(MenuItemChangedEvent event) {

        // Broadcast the updated menu item to connected clients
        messagingTemplate.convertAndSend(
                Topics.MENU_UPDATES,
                event.item()
        );
    }
}
