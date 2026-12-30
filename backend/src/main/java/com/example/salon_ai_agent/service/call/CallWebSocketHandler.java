package com.example.salon_ai_agent.service.call;

import com.example.salon_ai_agent.dto.ChatMessage;
import com.example.salon_ai_agent.dto.IncomingMessage;
import com.example.salon_ai_agent.dto.OutgoingMessage;
import com.example.salon_ai_agent.entity.call.CallState;
import com.example.salon_ai_agent.entity.service.SilenceTimerService;
import com.example.salon_ai_agent.service.ChatService;
import com.example.salon_ai_agent.entity.call.CallSession;
import com.example.salon_ai_agent.llm.GroqClient;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Component
@Slf4j
public class CallWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    private final SessionStore sessionStore;
    private final ChatService chatService;
    private final GroqClient groqClient;
    private final CallLogService callLogService;
    private final SilenceTimerService silenceTimerService;


    public CallWebSocketHandler(ObjectMapper objectMapper, SessionStore sessionStore, ChatService chatService, GroqClient groqClient, CallLogService callLogService, SilenceTimerService silenceTimerService) {
        this.objectMapper = objectMapper;
        this.sessionStore = sessionStore;
        this.chatService = chatService;
        this.groqClient = groqClient;
        this.callLogService = callLogService;
        this.silenceTimerService = silenceTimerService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("WebSocket connected: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {

        IncomingMessage incomingMessage;

        try {
            incomingMessage = objectMapper.readValue(
                    message.getPayload(),
                    IncomingMessage.class
            );
        } catch (Exception e) {
            OutgoingMessage error = new OutgoingMessage(
                    "ERROR",
                    null,
                    session.getId(),
                    "Invalid JSON message"
            );

            sendMessage(session, error);
            return;
        }

        if (incomingMessage.getType() == null ||
                incomingMessage.getType().isBlank()) {

            OutgoingMessage error = new OutgoingMessage(
                    "ERROR",
                    null,
                    session.getId(),
                    "Message type is required"
            );

            sendMessage(session, error);
            return;
        }

        String sessionId = session.getId();

        if ("CALL_START".equals(incomingMessage.getType())) {

            sessionStore.createSession(sessionId);

            CallSession callSession = sessionStore.getSession(sessionId);
            callSession.setState(CallState.LISTENING);

            callLogService.saveStartedCall(callSession);

            sendMessage(session, new OutgoingMessage(
                    "STATE_CHANGED",
                    callSession.getState().name(),
                    sessionId,
                    null
            ));

            OutgoingMessage outgoingMessage = new OutgoingMessage(
                    "CALL_STARTED",
                    null,
                    sessionId,
                    null
            );

            sendMessage(session, outgoingMessage);
        }
        else if ("USER_TEXT".equals(incomingMessage.getType())) {

            if (incomingMessage.getText() == null ||
                    incomingMessage.getText().isBlank()) {

                OutgoingMessage error = new OutgoingMessage(
                        "ERROR",
                        null,
                        session.getId(),
                        "Message text cannot be empty"
                );

                sendMessage(session, error);
                return;
            }

            silenceTimerService.cancel(sessionId);

            CallSession callSession = sessionStore.getSession(session.getId());

            if (callSession != null) {

                if (callSession.getState() != CallState.LISTENING) {
                    sendMessage(session, new OutgoingMessage(
                            "ERROR",
                            null,
                            session.getId(),
                            "Please wait. AI is processing your previous message."
                    ));
                    return;
                }

                if (incomingMessage.getText().length() > 1000) {

                    OutgoingMessage error = new OutgoingMessage(
                            "ERROR",
                            null,
                            session.getId(),
                            "Message is too long. Maximum 1000 characters."
                    );

                    sendMessage(session, error);
                    return;
                }

                String systemPrompt = chatService.loadSystemPrompt();

                ChatMessage chatMessage = new ChatMessage(
                        "user",
                        incomingMessage.getText()
                );

                callSession.getMessages().add(chatMessage);
                callSession.setState(CallState.THINKING);

                sendMessage(session, new OutgoingMessage(
                        "STATE_CHANGED",
                        callSession.getState().name(),
                        session.getId(),
                        null
                ));

                List<ChatMessage> history = callSession.getMessages();

                int start = Math.max(0, history.size() - 10);

                List<ChatMessage> recentHistory = history.subList(start, history.size());

                String aiReply;
                try {
                    aiReply = groqClient.callGroq(systemPrompt, recentHistory);
                } catch (Exception e) {
                    log.error("Groq call failed", e);
                    aiReply = "Sorry, I had a problem. Please say that again.";
                }

                ChatMessage assistantMessage = new ChatMessage(
                        "assistant",
                        aiReply
                );

                callSession.getMessages().add(assistantMessage);
                callSession.setState(CallState.SPEAKING);

                sendMessage(session, new OutgoingMessage(
                        "STATE_CHANGED",
                        callSession.getState().name(),
                        session.getId(),
                        null
                ));

                OutgoingMessage response = new OutgoingMessage(
                        "AI_REPLY",
                        aiReply,
                        session.getId(),
                        null
                );

                sendMessage(session, response);

                System.out.println("Total messages: " + callSession.getMessages().size());
                System.out.println("Customer message: " + incomingMessage.getText());
            }
            else {
                OutgoingMessage error = new OutgoingMessage(
                        "ERROR",
                        null,
                        session.getId(),
                        "No active call session. Send CALL_START first."
                );

                sendMessage(session, error);
            }
        }
        else if ("AI_SPEECH_ENDED".equals(incomingMessage.getType())){

            CallSession callSession = sessionStore.getSession(session.getId());

            if (callSession != null) {
                callSession.setState(CallState.LISTENING);

                sendMessage(session, new OutgoingMessage(
                        "STATE_CHANGED",
                        callSession.getState().name(),
                        session.getId(),
                        null
                ));
            }

            silenceTimerService.schedule(
                    session.getId(),
                    () -> {
                        CallSession currentSession =
                                sessionStore.getSession(session.getId());

                        if (session.isOpen()
                                && currentSession != null
                                && currentSession.getState() == CallState.LISTENING) {

                            try {

                                currentSession.getMessages().add(
                                        new ChatMessage("assistant", "Are you still there?")
                                );

                                sendMessage(session, new OutgoingMessage(
                                        "AI_TEXT",
                                        "Are you still there?",
                                        session.getId(),
                                        null
                                ));
                            } catch (Exception e) {
                                log.error("Error sending silence reminder", e);
                            }

                            silenceTimerService.schedule(
                                    session.getId(),
                                    () -> {

                                        CallSession secondSession =
                                                sessionStore.getSession(session.getId());

                                        if (session.isOpen()
                                                && secondSession != null
                                                && secondSession.getState() == CallState.LISTENING) {

                                            try {

                                                secondSession.getMessages().add(
                                                        new ChatMessage("assistant", "Thank you for calling. Goodbye!")
                                                );

                                                sendMessage(session, new OutgoingMessage(
                                                        "AI_GOODBYE",
                                                        "Thank you for calling. Goodbye!",
                                                        session.getId(),
                                                        null
                                                ));



                                            } catch (Exception e) {
                                                log.error("Error ending silent session", e);
                                            }
                                        }
                                    },
                                    10
                            );
                        }
                    },
                    10
            );
        }
        else if ("USER_INTERRUPTED".equals(incomingMessage.getType())) {

            CallSession callSession = sessionStore.getSession(sessionId);

            if (callSession != null && callSession.getState() == CallState.SPEAKING) {

                silenceTimerService.cancel(sessionId);

                callSession.setState(CallState.LISTENING);

                sendMessage(session, new OutgoingMessage(
                        "STATE_CHANGED",
                        callSession.getState().name(),
                        sessionId,
                        null
                ));
            }
        }
        else if ("CALL_END".equals(incomingMessage.getType())) {

            silenceTimerService.cancel(sessionId);

            CallSession callSession = sessionStore.getSession(session.getId());

            if (callSession != null) {

                callSession.setState(CallState.ENDED);

                sendMessage(session, new OutgoingMessage(
                        "STATE_CHANGED",
                        callSession.getState().name(),
                        session.getId(),
                        null
                ));

                callLogService.saveCompletedCall(callSession);
                sessionStore.removeSession(session.getId());
                callSession.setState(CallState.ENDED);
            }

            OutgoingMessage response = new OutgoingMessage(
                    "CALL_ENDED",
                    "Call ended successfully",
                    session.getId(),
                    null
            );

            sendMessage(session, response);
            session.close();
        }
        else {
            OutgoingMessage error = new OutgoingMessage(
                    "ERROR",
                    null,
                    session.getId(),
                    "Unknown message type"
            );

            sendMessage(session, error);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {

        silenceTimerService.cancel(session.getId());

        CallSession callSession = sessionStore.getSession(session.getId());

        if (callSession != null) {
            callLogService.saveFailedCall(callSession);
            sessionStore.removeSession(session.getId());
        }

        System.out.println("WebSocket disconnected: " + session.getId());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {

        System.out.println("WebSocket error: " + exception.getMessage());
    }

    private void sendMessage(WebSocketSession session, OutgoingMessage outgoingMessage) throws Exception {

        String json = objectMapper.writeValueAsString(outgoingMessage);

        session.sendMessage(new TextMessage(json));
    }

}
