package com.netxperts.lms.service;

import com.netxperts.lms.model.Course;
import com.netxperts.lms.model.Project;
import com.netxperts.lms.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final CourseService courseService;

    public ProjectService(ProjectRepository projectRepository, CourseService courseService) {
        this.projectRepository = projectRepository;
        this.courseService = courseService;
    }

    public Project createProject(Course course, String title, String description, int orderIndex) {
        Project project = new Project();
        project.setCourse(course);
        project.setTitle(title);
        project.setDescription(description);
        project.setOrderIndex(orderIndex);
        project.setActive(true);
        
        Project saved = projectRepository.save(project);
        courseService.updateProjectCount(course.getId());
        
        return saved;
    }

    public List<Project> findByCourse(Course course) {
        return projectRepository.findByCourseOrderByOrderIndexAsc(course);
    }

    public List<Project> findByCourseId(Long courseId) {
        return projectRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
    }

    public List<Project> findActiveByCourse(Course course) {
        return projectRepository.findByCourseAndActiveTrueOrderByOrderIndexAsc(course);
    }

    public Optional<Project> findById(Long id) {
        return projectRepository.findById(id);
    }

    public Project updateProject(Project project) {
        return projectRepository.save(project);
    }

    public void deleteProject(Long projectId) {
        projectRepository.findById(projectId).ifPresent(project -> {
            Long courseId = project.getCourse().getId();
            projectRepository.delete(project);
            courseService.updateProjectCount(courseId);
        });
    }

    public void toggleProjectStatus(Long projectId) {
        projectRepository.findById(projectId).ifPresent(project -> {
            project.setActive(!project.isActive());
            projectRepository.save(project);
        });
    }

    public int getNextOrderIndex(Course course) {
        List<Project> projects = findByCourse(course);
        return projects.isEmpty() ? 1 : projects.get(projects.size() - 1).getOrderIndex() + 1;
    }

    public long countByCourse(Course course) {
        return projectRepository.countByCourse(course);
    }
}
