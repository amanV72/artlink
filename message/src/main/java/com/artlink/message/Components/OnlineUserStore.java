package com.artlink.message.Components;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OnlineUserStore {
    private final Set<String> onlineUsers =
            ConcurrentHashMap.newKeySet();

    public void add(String userId) {
        onlineUsers.add(userId);
    }

    public void remove(String userId) {
        onlineUsers.remove(userId);
    }

    public boolean isOnline(String userId) {
        return onlineUsers.contains(userId);
    }
}
