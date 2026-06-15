package com.artlink.message.Components;

import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
@RequiredArgsConstructor
public class WenSocketEvents {
    private final OnlineUserStore store;

    @EventListener
    public void handleConnect(
            SessionConnectedEvent event) {

        String userId =
                event.getUser().getName();

        store.add(userId);
    }

    @EventListener
    public void handleDisconnect(
            SessionDisconnectEvent event) {

        String userId =
                event.getUser().getName();

        store.remove(userId);
    }
}
