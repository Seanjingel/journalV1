package com.AiInsight.service;

import okhttp3.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.*;

public class OpenAIService {

    private static final String OPENAI_API_KEY = "your_openai_key";
    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";

    public static String callGPT(String prompt) throws IOException {
        OkHttpClient client = new OkHttpClient();
        ObjectMapper mapper = new ObjectMapper();

        // Build JSON body
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("model", "gpt-4");

        List<Map<String, String>> messages = List.of(
                Map.of("role", "user", "content", prompt)
        );
        jsonMap.put("messages", messages);

        String json = mapper.writeValueAsString(jsonMap);

        Request request = new Request.Builder()
                .url(OPENAI_URL)
                .addHeader("Authorization", "Bearer " + OPENAI_API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(json, MediaType.get("application/json")))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String body = response.body().string();
            Map<?, ?> responseMap = mapper.readValue(body, Map.class);

            List<?> choices = (List<?>) responseMap.get("choices");
            Map<?, ?> firstChoice = (Map<?, ?>) choices.get(0);
            Map<?, ?> message = (Map<?, ?>) firstChoice.get("message");

            return message.get("content").toString();
        }
    }
}