package com.example.salon_ai_agent;

import com.example.salon_ai_agent.DTO.ChatMessage;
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

    public CallSession(String sessionId) {
        this.sessionId = sessionId;
        this.startTime = LocalDateTime.now();
    }
}
