package com.accordance.management.controller;

import com.accordance.management.entity.Task;
import com.accordance.management.service.GeminiAIService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final GeminiAIService geminiAIService;

    @PostMapping("/analyze")
    public ResponseEntity<AnalyzeResponse> analyzeProject(@RequestBody AnalyzeRequest request) {
        List<Task> tasks = geminiAIService.analyzeProjectAndGenerateTasks(request.getDescription());
        AnalyzeResponse response = new AnalyzeResponse();
        response.setTasks(tasks);
        response.setMessage("Successfully generated " + tasks.size() + " tasks");
        return ResponseEntity.ok(response);
    }

    @Data
    public static class AnalyzeRequest {
        private String description;
    }

    @Data
    public static class AnalyzeResponse {
        private List<Task> tasks;
        private String message;
    }
}