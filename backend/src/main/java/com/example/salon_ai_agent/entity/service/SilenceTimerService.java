package com.example.salon_ai_agent.entity.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.*;

@Component
public class SilenceTimerService {


    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(2);

    private final Map<String, ScheduledFuture<?>> timers =
            new ConcurrentHashMap<>();

    public void schedule(String sessionId, Runnable task, long delaySeconds) {
        cancel(sessionId);

        ScheduledFuture<?> future =
                scheduler.schedule(task, delaySeconds, TimeUnit.SECONDS);

        timers.put(sessionId, future);
    }

    public void cancel(String sessionId) {
        ScheduledFuture<?> future = timers.remove(sessionId);

        if (future != null) {
            future.cancel(false);
        }
    }
}
