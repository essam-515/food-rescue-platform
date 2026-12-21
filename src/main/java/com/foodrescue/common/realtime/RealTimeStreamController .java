package com.foodrescue.common.realtime;

import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api/stream")
public class RealTimeStreamController {

    private record Subscription(String email, SseEmitter emitter) {}

    private final List<Subscription> subscriptions = new CopyOnWriteArrayList<>();

    @GetMapping(value = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(Authentication auth) throws IOException {
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);
        Subscription subscription = new Subscription(auth.getName(), emitter);
        emitter.onCompletion(() -> subscriptions.remove(subscription));
        emitter.onTimeout(() -> subscriptions.remove(subscription));
        emitter.onError(error -> subscriptions.remove(subscription));
        emitter.send(SseEmitter.event().comment("connected"));
        subscriptions.add(subscription);
        return emitter;
    }

    public void sendTo(String email, String eventName, Map<String, Object> payload) {
        for (Subscription subscription : subscriptions) {
            if (!subscription.email().equals(email)) continue;
            try {
                subscription.emitter().send(SseEmitter.event().name(eventName).data(payload));
            } catch (IOException | IllegalStateException ex) {
                subscriptions.remove(subscription);
            }
        }
    }
}
