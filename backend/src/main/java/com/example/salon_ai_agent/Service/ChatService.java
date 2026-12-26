package com.example.salon_ai_agent.Service;

import com.example.salon_ai_agent.DTO.ChatMessage;
import com.example.salon_ai_agent.DTO.ChatRequestDTO;
import com.example.salon_ai_agent.DTO.ChatResponseDTO;
import com.example.salon_ai_agent.exception.GroqApiException;
import com.example.salon_ai_agent.llm.GroqClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;


@Service
@RequiredArgsConstructor
public class ChatService {

    private final GroqClient groqClient;

    @Value("classpath:prompts/system-prompt.txt")
    private Resource systemPromptResource;

    public ChatResponseDTO message(ChatRequestDTO request) {

        String systemPrompt = loadSystemPrompt();
        String userMessage = request.getMessage();

        try {
            String aiReply = groqClient.callGroq(
                    systemPrompt,
                    List.of(new ChatMessage("user", userMessage))
            );

            aiReply = aiReply.replaceAll("\\s+", " ").trim();

            return new ChatResponseDTO(aiReply);

        } catch (GroqApiException e) {
            return new ChatResponseDTO(
                    "Sorry, I'm unable to respond right now. Please try again later or let me connect you to our staff."
            );
        }
    }

    public String loadSystemPrompt() {
        try {
            return StreamUtils.copyToString(
                    systemPromptResource.getInputStream(),
                    StandardCharsets.UTF_8
            );
        } catch (IOException e) {
            throw new RuntimeException("Unable to load salon system prompt", e);
        }
    }

}
