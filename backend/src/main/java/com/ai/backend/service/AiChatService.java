package com.ai.backend.service;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AiChatService {

    @Value("${openai.api.key}")
    private String openaiApiKey;

    private final OkHttpClient client = new OkHttpClient();

    public String askQuestion(String context, String question) {

        try {
            JSONObject body = new JSONObject();
            body.put("model", "gpt-3.5-turbo");

            JSONArray messages = new JSONArray();
            messages.put(new JSONObject()
                    .put("role", "system")
                    .put("content", "You answer questions based only on the provided content."));
            messages.put(new JSONObject()
                    .put("role", "user")
                    .put("content",
                            "CONTENT:\n" + context + "\n\nQUESTION:\n" + question));

            body.put("messages", messages);

            Request request = new Request.Builder()
                    .url("https://api.openai.com/v1/chat/completions")
                    .addHeader("Authorization", "Bearer " + openaiApiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(
                            body.toString(),
                            MediaType.parse("application/json")))
                    .build();

            Response response = client.newCall(request).execute();
            String responseBody = response.body().string();

            JSONObject json = new JSONObject(responseBody);
            return json.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

        } catch (Exception e) {
            // 🔁 MOCK FALLBACK (NO API / NO QUOTA)
            return "Mock AI Answer: Based on the uploaded content, this section discusses the main ideas related to your question.";
        }
    }

    public String summarize(String context) {
        return askQuestion(context, "Summarize this content in 5-6 lines.");
    }
}
