package com.example.salon_ai_agent.repository;

import com.example.salon_ai_agent.entity.business.BusinessHours;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessHoursRepository extends JpaRepository<BusinessHours, Long> {
}
