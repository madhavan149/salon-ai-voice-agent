package com.example.salon_ai_agent.repository;

import com.example.salon_ai_agent.entity.service.Gender;
import com.example.salon_ai_agent.entity.service.Service;
import com.example.salon_ai_agent.entity.service.ServiceCategory;
import jdk.jfr.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceRepository extends JpaRepository<Service, Long> {

    List<Service> findByCategory_CategoryNameIgnoreCaseAndGender(String categoryName, Gender gender);

    List<Service> findByGender(Gender gender);

    List<Service> findByCategory_CategoryNameIgnoreCase(String categoryName);


}
