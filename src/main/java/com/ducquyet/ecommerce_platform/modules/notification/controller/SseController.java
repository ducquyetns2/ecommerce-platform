package com.ducquyet.ecommerce_platform.modules.notification.controller;

import com.ducquyet.ecommerce_platform.modules.auth.model.UserPrincipal;
import com.ducquyet.ecommerce_platform.modules.notification.service.SseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.Executor;

@RestController
@RequestMapping("/sse")
@RequiredArgsConstructor
public class SseController {

    private final SseService sseService;
    private final Executor applicationTaskExecutor;

    @GetMapping(
            value = "/connect",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter connect(
            @AuthenticationPrincipal UserPrincipal user
    ) {
        return sseService.connect(user.getUserId());
    }

    @PostMapping(
            value = "/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter stream(@RequestBody Map<String, Object> attributes, @AuthenticationPrincipal UserPrincipal user) {
        String userId = user.getUserId();
        SseEmitter emitter = new SseEmitter(360_000L);
        applicationTaskExecutor.execute(() -> {
            try {
                sseService.sendToUser(userId, "stream", emitter);
                emitter.send(SseEmitter.event().name("done").data(attributes));
                emitter.complete();
            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event().name("error")
                            .data("Không thể hoàn tất yêu cầu"));
                } catch (IOException ignored) {
                }
                emitter.completeWithError(e);
            }
        });
        return emitter;
    }
}
