package com.example.salon_ai_agent.controller;

import com.example.salon_ai_agent.dto.ChatRequestDTO;
import com.example.salon_ai_agent.dto.ChatResponseDTO;
import com.example.salon_ai_agent.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ChatResponseDTO sendMessage(
            @Valid @RequestBody ChatRequestDTO request) {

        return chatService.message(request);
    }
}
