package com.example.salon_ai_agent.repository;

import com.example.salon_ai_agent.entity.call.HandoffRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HandoffRequestRepository extends JpaRepository<HandoffRequest, Long> {

}
