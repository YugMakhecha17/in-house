package com.accordance.management.service;

import com.accordance.management.entity.Task;
import com.accordance.management.entity.ActivityLog;
import com.accordance.management.repository.TaskRepository;
import com.accordance.management.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final ActivityLogRepository activityLogRepository;

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
    }

    public List<Task> getTasksByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    public List<Task> getTasksByStatus(Task.TaskStatus status) {
        return taskRepository.findByStatus(status);
    }

    @Transactional
    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    @Transactional
    public Task updateTaskStatus(Long id, Task.TaskStatus newStatus) {
        Task task = getTaskById(id);
        Task.TaskStatus oldStatus = task.getStatus();
        task.setStatus(newStatus);
        Task updated = taskRepository.save(task);
        
        // Log activity
        ActivityLog log = new ActivityLog();
        log.setTask(task);
        log.setAction("Status Changed");
        log.setFromStatus(oldStatus != null ? oldStatus.name() : "PENDING");
        log.setToStatus(newStatus.name());
        activityLogRepository.save(log);
        
        return updated;
    }

    @Transactional
    public Task addToBacklog(Long id) {
        return updateTaskStatus(id, Task.TaskStatus.TODO);
    }

    @Transactional
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }
}