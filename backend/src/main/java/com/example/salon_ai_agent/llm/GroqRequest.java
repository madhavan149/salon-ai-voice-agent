package com.example.salon_ai_agent.llm;

import lombok.Data;

import java.util.List;

@Data
public class GroqRequest {

    private String model;
    private List<Message> messages;
    private double temperature;

    @Data
    public static class Message {
        private String role;
        private String content;
    }
}
