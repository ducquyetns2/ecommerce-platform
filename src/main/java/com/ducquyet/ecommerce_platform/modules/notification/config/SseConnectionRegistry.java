package com.ducquyet.ecommerce_platform.modules.notification.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SseConnectionRegistry {

    private final Map<String, SseEmitter> connections =
            new ConcurrentHashMap<>();

    public void register(String userId, SseEmitter emitter) {
        connections.put(userId, emitter);
    }

    public SseEmitter get(String userId) {
        return connections.get(userId);
    }

    public void remove(String userId, SseEmitter emitter) {
        connections.remove(userId, emitter);
    }

    public boolean isConnected(String userId) {
        return connections.containsKey(userId);
    }
}
