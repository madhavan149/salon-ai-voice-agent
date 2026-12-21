package com.example.salon_ai_agent.repository;

import com.example.salon_ai_agent.entity.customer.Customer;
import com.example.salon_ai_agent.entity.service.Gender;
import com.example.salon_ai_agent.entity.service.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, Long> {

    Optional<ServiceCategory> findByCategoryNameIgnoreCaseAndGender(String categoryName, Gender gender);
}
