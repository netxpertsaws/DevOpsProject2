package com.netxperts.lms.service;

import com.netxperts.lms.model.Course;
import com.netxperts.lms.model.User;
import com.netxperts.lms.repository.CourseRepository;
import com.netxperts.lms.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CourseService {

    private final CourseRepository courseRepository;
    private final ProjectRepository projectRepository;

    public CourseService(CourseRepository courseRepository, ProjectRepository projectRepository) {
        this.courseRepository = courseRepository;
        this.projectRepository = projectRepository;
    }

    public Course createCourse(String title, String description, String thumbnailUrl, 
                               int durationHours, User createdBy) {
        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        course.setThumbnailUrl(thumbnailUrl);
        course.setDurationHours(durationHours);
        course.setCreatedBy(createdBy);
        course.setActive(true);
        course.setTotalProjects(0);
        
        return courseRepository.save(course);
    }

    public List<Course> findAllActiveCourses() {
        return courseRepository.findByActiveTrueOrderByCreatedAtDesc();
    }

    public List<Course> findAllCourses() {
        return courseRepository.findAll();
    }

    public Optional<Course> findById(Long id) {
        return courseRepository.findById(id);
    }

    public Course findByIdWithProjects(Long id) {
        return courseRepository.findByIdWithProjects(id);
    }

    public Course updateCourse(Course course) {
        return courseRepository.save(course);
    }

    public void updateProjectCount(Long courseId) {
        courseRepository.findById(courseId).ifPresent(course -> {
            int count = projectRepository.countByCourseId(courseId);
            course.setTotalProjects(count);
            courseRepository.save(course);
        });
    }

    public void toggleCourseStatus(Long courseId) {
        courseRepository.findById(courseId).ifPresent(course -> {
            course.setActive(!course.isActive());
            courseRepository.save(course);
        });
    }

    public void deleteCourse(Long courseId) {
        courseRepository.deleteById(courseId);
    }

    public long countActiveCourses() {
        return courseRepository.countByActiveTrue();
    }
}
