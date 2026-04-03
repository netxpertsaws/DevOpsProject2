package com.netxperts.lms.model;

import javax.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "projects")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Project {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "order_index")
    private int orderIndex;
    
    // Google Drive File IDs
    @Column(name = "video_drive_id")
    private String videoDriveId;
    
    @Column(name = "video_url")
    private String videoUrl;
    
    @Column(name = "ppt_drive_id")
    private String pptDriveId;
    
    @Column(name = "ppt_url")
    private String pptUrl;
    
    @Column(name = "notes_drive_id")
    private String notesDriveId;
    
    @Column(name = "notes_url")
    private String notesUrl;
    
    // Short Notes (stored in database)
    @Column(name = "short_notes", columnDefinition = "TEXT")
    private String shortNotes;
    
    // Assignment
    @Column(name = "assignment_title")
    private String assignmentTitle;
    
    @Column(name = "assignment_description", columnDefinition = "TEXT")
    private String assignmentDescription;
    
    @Column(name = "assignment_drive_id")
    private String assignmentDriveId;
    
    @Column(name = "assignment_url")
    private String assignmentUrl;
    
    @Column(name = "thumbnail_url")
    private String thumbnailUrl;
    
    @Column(name = "duration_minutes")
    private int durationMinutes;
    
    private boolean active = true;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
    
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<ProjectProgress> progressRecords = new HashSet<>();
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
