package com.accordance.management.service;

import com.accordance.management.entity.ActivityLog;
import com.accordance.management.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityLogService {
    private final ActivityLogRepository activityLogRepository;

    public List<ActivityLog> getRecentActivities() {
        return activityLogRepository.findTop20ByOrderByTimestampDesc();
    }

    public List<ActivityLog> getActivitiesByTask(Long taskId) {
        return activityLogRepository.findByTaskIdOrderByTimestampDesc(taskId);
    }
}