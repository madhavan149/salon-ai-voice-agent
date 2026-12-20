package com.example.salon_ai_agent.repository;

import com.example.salon_ai_agent.entity.call.CallLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CallLogRepository extends JpaRepository<CallLog, Long> {
}
