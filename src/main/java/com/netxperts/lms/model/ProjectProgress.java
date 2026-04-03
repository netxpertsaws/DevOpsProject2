package com.netxperts.lms.model;

import javax.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "project_progress", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"student_id", "project_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectProgress {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
    
    @Column(name = "video_watched")
    private boolean videoWatched = false;
    
    @Column(name = "ppt_viewed")
    private boolean pptViewed = false;
    
    @Column(name = "notes_read")
    private boolean notesRead = false;
    
    @Column(name = "assignment_completed")
    private boolean assignmentCompleted = false;
    
    @Column(name = "video_progress_percent")
    private int videoProgressPercent = 0;
    
    @Column(name = "completed")
    private boolean completed = false;
    
    @Column(name = "completion_date")
    private LocalDateTime completionDate;
    
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        startedAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        // Check if all items are completed
        if (videoWatched && pptViewed && notesRead && assignmentCompleted && !completed) {
            completed = true;
            completionDate = LocalDateTime.now();
        }
    }
    
    // Calculate overall progress percentage
    public int getProgressPercentage() {
        int total = 0;
        int completed = 0;
        
        total += 4; // 4 items: video, ppt, notes, assignment
        
        if (videoWatched) completed++;
        if (pptViewed) completed++;
        if (notesRead) completed++;
        if (assignmentCompleted) completed++;
        
        return (int) ((completed * 100.0) / total);
    }
}
