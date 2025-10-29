package com.accordance.management.repository;

import com.accordance.management.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findByTaskIdOrderByTimestampDesc(Long taskId);
    List<ActivityLog> findTop20ByOrderByTimestampDesc();
}