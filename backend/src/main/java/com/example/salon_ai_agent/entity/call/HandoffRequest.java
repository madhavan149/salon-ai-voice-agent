package com.example.salon_ai_agent.entity.call;

import com.example.salon_ai_agent.entity.customer.Customer;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "hand_off_request")
@Setter
@Getter
@NoArgsConstructor
public class HandoffRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    private String phoneNumber;

    private String reason;

    @Enumerated(EnumType.STRING)
    private HandoffStatus status;
}
