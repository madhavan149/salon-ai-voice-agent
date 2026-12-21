package com.example.salon_ai_agent.repository;

import com.example.salon_ai_agent.entity.customer.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {


}
