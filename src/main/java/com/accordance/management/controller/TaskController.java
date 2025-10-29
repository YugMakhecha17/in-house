package com.accordance.management.controller;

import com.accordance.management.entity.Task;
import com.accordance.management.service.TaskService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;

    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks() {
        return ResponseEntity.ok(taskService.getAllTasks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTask(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<Task>> getTasksByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(taskService.getTasksByProject(projectId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Task>> getTasksByStatus(@PathVariable Task.TaskStatus status) {
        return ResponseEntity.ok(taskService.getTasksByStatus(status));
    }

    @PostMapping("/{id}/add-to-backlog")
    public ResponseEntity<Task> addToBacklog(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.addToBacklog(id));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Task> updateTaskStatus(
            @PathVariable Long id,
            @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(taskService.updateTaskStatus(id, request.getStatus()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/board")
    public ResponseEntity<Map<String, List<Task>>> getBoardTasks() {
        return ResponseEntity.ok(Map.of(
            "TODO", taskService.getTasksByStatus(Task.TaskStatus.TODO),
            "IN_PROGRESS", taskService.getTasksByStatus(Task.TaskStatus.IN_PROGRESS),
            "DONE", taskService.getTasksByStatus(Task.TaskStatus.DONE)
        ));
    }

    @Data
    public static class StatusUpdateRequest {
        private Task.TaskStatus status;
    }
}