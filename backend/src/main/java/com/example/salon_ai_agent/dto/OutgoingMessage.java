package com.example.salon_ai_agent.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OutgoingMessage {

    private String type;
    private String text;
    private String sessionId;
    private String message;
}