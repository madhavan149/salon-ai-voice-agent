package com.example.salon_ai_agent.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class IncomingMessage {

    private String type;
    private String text;
}
