package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.ClarificationResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Service
public class GroqService {

    @Value("${groq.api-key:}")
    private String apiKey;

    @Value("${groq.model}")
    private String model;

    @Value("${groq.base-url}")
    private String baseUrl;

    @Autowired
    private ObjectMapper objectMapper;

    private static final Map<String, Object> SCHEMA = Map.of(
            "type", "object",
            "properties", Map.of(
                    "outOfScope", Map.of("type", "boolean"),
                    "needsClarification", Map.of("type", "boolean"),
                    "questions", Map.of("type", "array", "items", Map.of("type", "string"))),
            "required", List.of("outOfScope", "needsClarification", "questions"),
            "additionalProperties", false);

    public ClarificationResponse askAi(String prompt, String text) {
        if (apiKey.isBlank()) {
            System.out.println("GROQ_API_KEY er ikke sat - AI'en er slået fra");
            return null;
        }

        Map<String, Object> body = Map.of(
                "model", model,
                "temperature", 0, // samme tekst giver samme svar hver gang
                "messages", List.of(
                        Map.of("role", "system", "content", prompt),
                        Map.of("role", "user", "content", text)),
                "response_format", Map.of(
                        "type", "json_schema",
                        "json_schema", Map.of("name", "clarification", "strict", true, "schema", SCHEMA)));

        try {
            Map response = RestClient.create(baseUrl).post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            List choices = (List) response.get("choices");
            Map message = (Map) ((Map) choices.get(0)).get("message");
            String content = (String) message.get("content");

            ClarificationResponse result = objectMapper.readValue(content, ClarificationResponse.class);

            if (!result.isNeedsClarification()) {
                result.getQuestions().clear();
            }
            return result;

        } catch (Exception e) {
            System.out.println("Fejl ved kald til Groq: " + e.getMessage());
            return null;
        }
    }
}
