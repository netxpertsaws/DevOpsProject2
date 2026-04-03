package com.netxperts.lms.service;

import com.netxperts.lms.model.*;
import com.netxperts.lms.repository.ProjectProgressRepository;
import com.netxperts.lms.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProgressService {

    private final ProjectProgressRepository progressRepository;
    private final ProjectRepository projectRepository;
    private final CertificateService certificateService;

    public ProgressService(ProjectProgressRepository progressRepository, 
                          ProjectRepository projectRepository,
                          CertificateService certificateService) {
        this.progressRepository = progressRepository;
        this.projectRepository = projectRepository;
        this.certificateService = certificateService;
    }

    public ProjectProgress getOrCreateProgress(User student, Project project) {
        return progressRepository.findByStudentAndProject(student, project)
                .orElseGet(() -> {
                    ProjectProgress progress = new ProjectProgress();
                    progress.setStudent(student);
                    progress.setProject(project);
                    return progressRepository.save(progress);
                });
    }

    public void markVideoWatched(User student, Project project) {
        ProjectProgress progress = getOrCreateProgress(student, project);
        progress.setVideoWatched(true);
        checkAndUpdateCompletion(progress);
        progressRepository.save(progress);
        checkCourseCompletion(student, project.getCourse());
    }

    public void markPptViewed(User student, Project project) {
        ProjectProgress progress = getOrCreateProgress(student, project);
        progress.setPptViewed(true);
        checkAndUpdateCompletion(progress);
        progressRepository.save(progress);
        checkCourseCompletion(student, project.getCourse());
    }

    public void markNotesRead(User student, Project project) {
        ProjectProgress progress = getOrCreateProgress(student, project);
        progress.setNotesRead(true);
        checkAndUpdateCompletion(progress);
        progressRepository.save(progress);
        checkCourseCompletion(student, project.getCourse());
    }

    public void markAssignmentCompleted(User student, Project project) {
        ProjectProgress progress = getOrCreateProgress(student, project);
        progress.setAssignmentCompleted(true);
        checkAndUpdateCompletion(progress);
        progressRepository.save(progress);
        checkCourseCompletion(student, project.getCourse());
    }

    public void updateVideoProgress(User student, Project project, int percent) {
        ProjectProgress progress = getOrCreateProgress(student, project);
        progress.setVideoProgressPercent(percent);
        if (percent >= 90) {
            progress.setVideoWatched(true);
        }
        checkAndUpdateCompletion(progress);
        progressRepository.save(progress);
    }

    private void checkAndUpdateCompletion(ProjectProgress progress) {
        if (progress.isVideoWatched() && progress.isPptViewed() && 
            progress.isNotesRead() && progress.isAssignmentCompleted()) {
            progress.setCompleted(true);
            progress.setCompletionDate(LocalDateTime.now());
        }
    }

    public int getCourseProgressPercentage(User student, Course course) {
        List<Project> projects = projectRepository.findByCourseAndActiveTrueOrderByOrderIndexAsc(course);
        if (projects.isEmpty()) return 0;

        long completedCount = progressRepository.countCompletedByStudentAndCourseId(student, course.getId());
        return (int) ((completedCount * 100.0) / projects.size());
    }

    public List<ProjectProgress> getStudentProgressForCourse(User student, Long courseId) {
        return progressRepository.findByStudentAndCourseId(student, courseId);
    }

    public Optional<ProjectProgress> getProgress(User student, Project project) {
        return progressRepository.findByStudentAndProject(student, project);
    }

    public boolean isProjectCompleted(User student, Project project) {
        return progressRepository.existsByStudentAndProjectAndCompletedTrue(student, project);
    }

    private void checkCourseCompletion(User student, Course course) {
        int progress = getCourseProgressPercentage(student, course);
        if (progress == 100) {
            // Generate certificate if not already exists
            if (!certificateService.existsForStudentAndCourse(student, course)) {
                certificateService.generateCertificate(student, course);
            }
        }
    }

    public long countCompletedProjects(User student) {
        return progressRepository.countCompletedProjectsByStudent(student.getId());
    }
}
