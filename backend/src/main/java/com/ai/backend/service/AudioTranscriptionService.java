package com.ai.backend.service;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

@Service
public class AudioTranscriptionService {

    @Value("${openai.api.key}")
    private String openaiApiKey;

    public String transcribe(MultipartFile audioFile) throws Exception {

        // Save temp file
        File tempFile = File.createTempFile("audio-", audioFile.getOriginalFilename());
        audioFile.transferTo(tempFile);

        OkHttpClient client = new OkHttpClient();

        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                        "file",
                        tempFile.getName(),
                        RequestBody.create(
                                tempFile,
                                MediaType.parse("audio/mpeg")
                        )
                )
                .addFormDataPart("model", "whisper-1")
                .build();

        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/audio/transcriptions")
                .addHeader("Authorization", "Bearer " + openaiApiKey)
                .post(requestBody)
                .build();

        Response response = client.newCall(request).execute();
        String responseBody = response.body().string();

        tempFile.delete();

        JSONObject json = new JSONObject(responseBody);

        // ✅ SAFE PARSING
        if (json.has("text")) {
            return json.getString("text");
        }

        // Handle OpenAI error response
       if (json.has("error")) {
    JSONObject error = json.getJSONObject("error");

    // 🔁 MOCK FALLBACK (NO API CREDITS)
    return "Mock transcription: Audio transcription unavailable due to API quota limit.";
}


        // Fallback
        return "No transcription text returned by Whisper API";
    }
}
