package com.example.salon_ai_agent.entity.business;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class BusinessInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String salonName;

    private String description;

    private String phone;

    private String address;

    private String city;

    private Boolean isActive;

}
