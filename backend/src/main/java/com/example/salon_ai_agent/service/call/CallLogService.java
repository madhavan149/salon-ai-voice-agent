package com.example.salon_ai_agent.service.call;

import com.example.salon_ai_agent.entity.call.CallSession;
import com.example.salon_ai_agent.dto.ChatMessage;
import com.example.salon_ai_agent.entity.call.CallLog;
import com.example.salon_ai_agent.entity.call.CallStatus;
import com.example.salon_ai_agent.repository.CallLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CallLogService {

    private final CallLogRepository callLogRepository;

    public CallLogService(CallLogRepository callLogRepository) {
        this.callLogRepository = callLogRepository;
    }

    public CallLog saveCallLog(CallLog callLog) {
        return callLogRepository.save(callLog);
    }

    public void saveStartedCall(CallSession session) {

        CallLog callLog = new CallLog();

        callLog.setSessionId(session.getSessionId());
        callLog.setCallStatus(CallStatus.IN_PROGRESS);

        callLogRepository.save(callLog);
    }

    public void saveCompletedCall(CallSession session) {

        CallLog callLog = callLogRepository
                .findBySessionId(session.getSessionId())
                .orElseThrow(() -> new RuntimeException("Call log not found"));

        callLog.setEndedAt(LocalDateTime.now());
        callLog.setCallStatus(CallStatus.COMPLETED);

        StringBuilder transcript = new StringBuilder();

        for (ChatMessage message : session.getMessages()) {
            transcript.append(message.getRole())
                    .append(": ")
                    .append(message.getText())
                    .append("\n");
        }

        callLog.setTranscript(transcript.toString());

        callLogRepository.save(callLog);
    }

    public void saveFailedCall(CallSession session) {

        CallLog callLog = callLogRepository
                .findBySessionId(session.getSessionId())
                .orElseThrow(() -> new RuntimeException("Call log not found"));

        callLog.setEndedAt(LocalDateTime.now());
        callLog.setCallStatus(CallStatus.FAILED);

        StringBuilder transcript = new StringBuilder();

        for (ChatMessage message : session.getMessages()) {
            transcript.append(message.getRole())
                    .append(": ")
                    .append(message.getText())
                    .append("\n");
        }

        callLog.setTranscript(transcript.toString());

        callLogRepository.save(callLog);
    }

}
