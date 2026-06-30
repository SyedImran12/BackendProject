package com.resume.backend.resume_ai_backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@Service
public class ResumeServiceImpl implements ResumeService{

    private ChatClient chatClient;

    public ResumeServiceImpl(ChatClient.Builder builder){
        this.chatClient = builder.build();
    }

    @Override
    public Map<String, Object> generateResumeResponse(String userResumeDescription, String jobDescription, String template) throws IOException {

        if (userResumeDescription == null || userResumeDescription.trim().isEmpty()) {
            throw new IllegalArgumentException("User description cannot be null or empty");
        }

        String promptString = this.loadPromptFromFile("resume_prompt.txt");

        Map<String, String> values = new HashMap<>();
        values.put("userDescription", userResumeDescription);
        values.put("jobDescription", jobDescription == null ? "" : jobDescription);
        values.put("template", template == null || template.isBlank() ? "classic" : template);

        String promptContent = this.putValuesToTemplate(promptString, values);

        Prompt prompt = new Prompt(promptContent);

        String response = chatClient.prompt(prompt).call().content();

        Map<String, Object> parsedResponse = parseMultipleResponses(response);
        Object data = parsedResponse.get("data");

        if (data instanceof Map<?, ?> dataMap) {
            return (Map<String, Object>) dataMap;
        }

        return parsedResponse;
    }

    String loadPromptFromFile(String filename) throws IOException {
        Path path = new ClassPathResource(filename).getFile().toPath();
        return Files.readString(path);
    }

    String putValuesToTemplate(String template, Map<String, String> values) {
        for (Map.Entry<String, String> entry : values.entrySet()) {

            template = template.replace("{{" + entry.getKey() + "}}", entry.getValue());

        }
        return template;
    }

    public static Map<String, Object> parseMultipleResponses(String response) {
        Map<String, Object> jsonResponse = new HashMap<>();

        if (response == null || response.isBlank()) {
            jsonResponse.put("data", null);
            jsonResponse.put("think", null);
            return jsonResponse;
        }

        // Extract content inside <think> tags
        int thinkTagStart = response.indexOf("<think>");
        int thinkStart = thinkTagStart + 7;
        int thinkEnd = response.indexOf("</think>");
        if (thinkTagStart != -1 && thinkEnd != -1 && thinkStart < thinkEnd) {
            String thinkContent = response.substring(thinkStart, thinkEnd).trim();
            jsonResponse.put("think", thinkContent);
        } else {
            jsonResponse.put("think", null); // Handle missing <think> tags
        }

        String jsonContent = extractJson(response);
        if (jsonContent != null) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                Map<String, Object> dataContent = objectMapper.readValue(jsonContent, Map.class);
                jsonResponse.put("data", dataContent);
            } catch (Exception e) {
                jsonResponse.put("data", null);
                System.err.println("Invalid JSON format in the response: " + e.getMessage());
            }
        } else {
            jsonResponse.put("data", null);
        }

        return jsonResponse;
    }

    private static String extractJson(String response) {
        int fencedStart = response.indexOf("```json");
        if (fencedStart != -1) {
            int jsonStart = fencedStart + 7;
            int jsonEnd = response.indexOf("```", jsonStart);
            if (jsonEnd != -1 && jsonStart < jsonEnd) {
                return response.substring(jsonStart, jsonEnd).trim();
            }
        }

        int firstBrace = response.indexOf("{");
        int lastBrace = response.lastIndexOf("}");
        if (firstBrace != -1 && lastBrace != -1 && firstBrace < lastBrace) {
            return response.substring(firstBrace, lastBrace + 1).trim();
        }

        return null;
    }
}
