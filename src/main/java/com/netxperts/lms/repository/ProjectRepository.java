package com.netxperts.lms.repository;

import com.netxperts.lms.model.Course;
import com.netxperts.lms.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    List<Project> findByCourseOrderByOrderIndexAsc(Course course);
    
    List<Project> findByCourseIdOrderByOrderIndexAsc(Long courseId);
    
    List<Project> findByCourseAndActiveTrueOrderByOrderIndexAsc(Course course);
    
    long countByCourse(Course course);
    
    long countByCourseAndActiveTrue(Course course);
    
    int countByCourseId(Long courseId);
}
