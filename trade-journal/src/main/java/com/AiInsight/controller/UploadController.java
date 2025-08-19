package com.AiInsight.controller;

import com.AiInsight.service.OpenAIService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;

@RestController
@RequestMapping("/api")
public class UploadController {

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeCSV(@RequestParam("file") MultipartFile file) {
        try {
            // Read CSV content
            String csvContent = new String(file.getBytes());

            // Build prompt for AI
            String prompt = "Analyze the following data and give insights:\n\n" + csvContent;

            // Call OpenAI
            String insights = OpenAIService.callGPT(prompt);

            return ResponseEntity.ok(Collections.singletonMap("insights", insights));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
}
