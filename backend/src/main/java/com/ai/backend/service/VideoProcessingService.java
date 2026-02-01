package com.ai.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.BufferedReader;
import java.io.InputStreamReader;

@Service
public class VideoProcessingService {

    public File extractAudioFromVideo(MultipartFile videoFile) throws Exception {

        System.out.println("VIDEO: Upload received -> " + videoFile.getOriginalFilename());

        // 1️⃣ Save video temporarily
        File videoTemp = File.createTempFile("video-", ".mp4");
        videoFile.transferTo(videoTemp);
        System.out.println("VIDEO: Saved temp video at " + videoTemp.getAbsolutePath());

        // 2️⃣ Output audio file
        File audioTemp = File.createTempFile("audio-", ".mp3");
        System.out.println("VIDEO: Audio will be saved at " + audioTemp.getAbsolutePath());

        // 3️⃣ FFmpeg command
        ProcessBuilder processBuilder = new ProcessBuilder(
                "ffmpeg",
                "-y",                        // overwrite output if exists
                "-i", videoTemp.getAbsolutePath(),
                "-vn",                       // no video
                "-acodec", "mp3",
                audioTemp.getAbsolutePath()
        );

        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();

        // 4️⃣ READ FFmpeg OUTPUT (VERY IMPORTANT – PREVENTS HANG)
        BufferedReader reader =
                new BufferedReader(new InputStreamReader(process.getInputStream()));

        String line;
        while ((line = reader.readLine()) != null) {
            System.out.println("FFMPEG: " + line);
        }

        int exitCode = process.waitFor();
        System.out.println("FFMPEG finished with exit code: " + exitCode);

        // 5️⃣ Validate FFmpeg result
        if (exitCode != 0 || !audioTemp.exists() || audioTemp.length() == 0) {
            videoTemp.delete();
            audioTemp.delete();
            throw new RuntimeException("FFmpeg failed to extract audio from video");
        }

        // 6️⃣ Cleanup video temp
        videoTemp.delete();
        System.out.println("VIDEO: Audio extraction successful");

        return audioTemp;
    }
}
