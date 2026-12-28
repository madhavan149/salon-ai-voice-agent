package com.example.salon_ai_agent.llm;

import com.example.salon_ai_agent.dto.ChatMessage;
import com.example.salon_ai_agent.exception.GroqApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class GroqClient {

    @Value("${groq.api.url}")
    private String apiUrl;

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.model}")
    private String model;

    private final RestClient restClient;

    //constructor
    public GroqClient() {
        this.restClient = RestClient.builder()
                .requestFactory(createRequestFactory())
                .build();
    }

    //helper method
    private ClientHttpRequestFactory createRequestFactory() {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(10_000);
        factory.setReadTimeout(10_000);

        return factory;
    }

    private RestClient.RequestBodySpec createRequest() {
        return restClient.post()
                .uri(apiUrl)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json");
    }

    public String callGroq(String systemPrompt, List<ChatMessage> history) {

        try{

            GroqRequest request = new GroqRequest();

            request.setModel(model);
            request.setTemperature(0.3);

            GroqRequest.Message systemMessage = new GroqRequest.Message();
            systemMessage.setRole("system");
            systemMessage.setContent(systemPrompt);

            List<GroqRequest.Message> messages = new java.util.ArrayList<>();

            messages.add(systemMessage);

            for (ChatMessage chat : history) {
                GroqRequest.Message msg = new GroqRequest.Message();
                msg.setRole(chat.getRole());
                msg.setContent(chat.getText());
                messages.add(msg);
            }

            request.setMessages(messages);

            GroqResponse response = createRequest()
                    .body(request)
                    .retrieve()
                    .body(GroqResponse.class);

            if (response == null ||
                    response.getChoices() == null ||
                    response.getChoices().isEmpty() ||
                    response.getChoices().get(0).getMessage() == null) {

                throw new RuntimeException("Groq returned an empty response");
            }

            return response.getChoices().get(0).getMessage().getContent();

        } catch (Exception e) {

            throw new GroqApiException(
                    "Unable to communicate with Groq AI",
                    e
            );
        }

    }


}
