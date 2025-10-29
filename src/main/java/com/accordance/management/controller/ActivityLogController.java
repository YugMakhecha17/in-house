package com.accordance.management.controller;

import com.accordance.management.entity.ActivityLog;
import com.accordance.management.service.ActivityLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityLogController {
    private final ActivityLogService activityLogService;

    @GetMapping("/recent")
    public ResponseEntity<List<ActivityLog>> getRecentActivities() {
        return ResponseEntity.ok(activityLogService.getRecentActivities());
    }

    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<ActivityLog>> getTaskActivities(@PathVariable Long taskId) {
        return ResponseEntity.ok(activityLogService.getActivitiesByTask(taskId));
    }
}