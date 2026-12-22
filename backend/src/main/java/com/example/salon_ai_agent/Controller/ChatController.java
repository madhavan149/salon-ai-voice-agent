package com.example.salon_ai_agent.Controller;

import com.example.salon_ai_agent.DTO.ChatRequestDTO;
import com.example.salon_ai_agent.DTO.ChatResponseDTO;
import com.example.salon_ai_agent.Service.ChatService;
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
