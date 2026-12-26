package com.example.salon_ai_agent.repository;

import com.example.salon_ai_agent.entity.call.CallLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CallLogRepository extends JpaRepository<CallLog, Long> {

    Optional<CallLog> findBySessionId(String sessionId);
}
