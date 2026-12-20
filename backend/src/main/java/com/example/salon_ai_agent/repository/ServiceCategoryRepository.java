package com.example.salon_ai_agent.repository;

import com.example.salon_ai_agent.entity.service.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, Long> {
}
