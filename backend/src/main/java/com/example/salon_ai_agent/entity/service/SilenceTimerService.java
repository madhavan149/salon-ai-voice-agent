package com.example.salon_ai_agent.entity.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

@Component
public class SilenceTimerService {

    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(2);

    private final Map<String, ScheduledFuture<?>> timers =
            new ConcurrentHashMap<>();
}
