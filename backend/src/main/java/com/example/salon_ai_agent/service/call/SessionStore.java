package com.example.salon_ai_agent.service.call;

import com.example.salon_ai_agent.entity.call.CallSession;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionStore {

    private final Map<String, CallSession> sessions = new ConcurrentHashMap<>();

    public void createSession(String sessionId) {
        sessions.put(sessionId, new CallSession(sessionId));
    }

    public CallSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public void removeSession(String sessionId) {
        sessions.remove(sessionId);
    }

}