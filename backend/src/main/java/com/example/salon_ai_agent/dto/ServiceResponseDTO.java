package com.example.salon_ai_agent.dto;

import com.example.salon_ai_agent.entity.service.Gender;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ServiceResponseDTO {

    private String name;

    private String categoryName;

    private Gender gender;

    private BigDecimal price;

    private Integer durationMinutes;

    private String description;
}
