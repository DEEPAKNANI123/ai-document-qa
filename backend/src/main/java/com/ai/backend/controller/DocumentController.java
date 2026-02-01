package com.ai.backend.controller;

import com.ai.backend.dto.ChatRequest;
import com.ai.backend.dto.SummaryRequest;
import com.ai.backend.entity.Document;
import com.ai.backend.service.AiChatService;
import com.ai.backend.service.AudioTranscriptionService;
import com.ai.backend.service.DocumentService;
import com.ai.backend.service.VideoProcessingService;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin
public class DocumentController {

    private final DocumentService documentService;
    private final AudioTranscriptionService audioService;
    private final VideoProcessingService videoService;
    private final AiChatService aiChatService;

    public DocumentController(
            DocumentService documentService,
            AudioTranscriptionService audioService,
            VideoProcessingService videoService,
            AiChatService aiChatService
    ) {
        this.documentService = documentService;
        this.audioService = audioService;
        this.videoService = videoService;
        this.aiChatService = aiChatService;
    }

    // -------------------- TEST --------------------
    @GetMapping("/test")
    public String test() {
        return "Backend is working!";
    }

    // -------------------- PDF UPLOAD --------------------
    @PostMapping(
            value = "/upload-pdf",
            consumes = "multipart/form-data"
    )
    public Document uploadPdf(@RequestParam("file") MultipartFile file) throws Exception {
        return documentService.savePdf(file);
    }

    // -------------------- AUDIO UPLOAD --------------------
    @PostMapping(
            value = "/upload-audio",
            consumes = "multipart/form-data"
    )
    public Document uploadAudio(@RequestParam("file") MultipartFile file) throws Exception {

        String transcription = audioService.transcribe(file);

        return documentService.saveDocument(
                file.getOriginalFilename(),
                transcription,
                "AUDIO"
        );
    }

    // -------------------- VIDEO UPLOAD --------------------
    @PostMapping(
            value = "/upload-video",
            consumes = "multipart/form-data"
    )
    public Document uploadVideo(@RequestParam("file") MultipartFile file) throws Exception {

        // Extract audio from video using FFmpeg
        File audioFile = videoService.extractAudioFromVideo(file);

        // Convert extracted audio to MultipartFile
        MockMultipartFile audioMultipart =
                new MockMultipartFile(
                        "file",
                        audioFile.getName(),
                        "audio/mpeg",
                        Files.readAllBytes(audioFile.toPath())
                );

        // Transcribe audio (real or mock fallback)
        String transcription = audioService.transcribe(audioMultipart);

        audioFile.delete();

        return documentService.saveDocument(
                file.getOriginalFilename(),
                transcription,
                "VIDEO"
        );
    }

    // -------------------- AI CHATBOT --------------------
    @PostMapping("/chat")
    public String chat(@RequestBody ChatRequest request) {

        String content = documentService
                .getDocumentById(request.documentId)
                .getExtractedText();

        return aiChatService.askQuestion(content, request.question);
    }

    // -------------------- SUMMARY --------------------
    @PostMapping("/summary")
    public String summarize(@RequestBody SummaryRequest request) {

        String content = documentService
                .getDocumentById(request.documentId)
                .getExtractedText();

        return aiChatService.summarize(content);
    }
}
