package com.example.salon_ai_agent.entity.call;

import com.example.salon_ai_agent.dto.ChatMessage;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CallSession {

    private String sessionId;
    private LocalDateTime startTime;
    private List<ChatMessage> messages = new ArrayList<>();
    private CallState state = CallState.IDLE;
    private boolean silenceReminderSent = false;
    private long lastActivityTime;

    public CallSession(String sessionId) {
        this.sessionId = sessionId;
        this.startTime = LocalDateTime.now();
        this.lastActivityTime = System.currentTimeMillis();
    }
}
