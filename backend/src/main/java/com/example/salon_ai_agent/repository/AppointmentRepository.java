package com.example.salon_ai_agent.repository;

import com.example.salon_ai_agent.entity.appointment.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
}
