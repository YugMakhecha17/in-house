package com.accordance.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "tasks")
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department suggestedDepartment;
    
    @ManyToOne
    @JoinColumn(name = "assignee_id")
    private Employee assignee;
    
    private LocalDate suggestedDueDate;
    
    @Enumerated(EnumType.STRING)
    private Priority priority;
    
    private Integer storyPoints;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.PENDING;
    
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;
    
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    public enum Priority {
        LOW, MEDIUM, HIGH
    }
    
    public enum TaskStatus {
        PENDING, TODO, IN_PROGRESS, DONE
    }
}