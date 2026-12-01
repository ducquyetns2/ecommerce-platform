package com.ducquyet.ecommerce_platform.modules.notification.service;

import com.ducquyet.ecommerce_platform.modules.notification.config.SseConnectionRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class SseService {

    private static final long SSE_TIMEOUT = 30 * 60 * 1000L;

    private final SseConnectionRegistry registry;

    public SseEmitter connect(String userId) {

        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);

        registry.register(userId, emitter);

        emitter.onCompletion(() ->
                registry.remove(userId, emitter)
        );
        emitter.onTimeout(emitter::complete);
        emitter.onError(error -> emitter.complete());
        return emitter;
    }

    public void sendToUser(String userId, String eventName, Object data) {

        SseEmitter emitter = registry.get(userId);

        if (emitter == null) {
            return;
        }
        try {
            emitter.send(
                    SseEmitter.event()
                            .name(eventName)
                            .data(data)
            );
        } catch (IOException | IllegalStateException exception) {
            registry.remove(userId, emitter);
        }
    }

    public void sendToUser(String userId, String eventName, SseEmitter emitter) {

        if (emitter == null) {
            return;
        }
        for (int i = 0; i < 10; i++) {
            try {
                emitter.send(
                        SseEmitter.event()
                                .name(eventName)
                                .data("Data is gennerating: Loading ... " + i)
                );
            } catch (IOException | IllegalStateException exception) {
                registry.remove(userId, emitter);
            }
        }
    }

    public void disconnect(String userId) {

        SseEmitter emitter = registry.get(userId);

        if (emitter != null) {
            registry.remove(userId, emitter);
            emitter.complete();
        }
    }
}