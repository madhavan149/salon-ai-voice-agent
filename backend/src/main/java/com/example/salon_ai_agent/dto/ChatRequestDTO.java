package com.example.salon_ai_agent.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatRequestDTO {

    @NotBlank(message = "Message cannot be empty")
    private String message;

}
