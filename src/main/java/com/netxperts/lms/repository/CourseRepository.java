package com.netxperts.lms.repository;

import com.netxperts.lms.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    
    List<Course> findByActiveTrue();
    
    List<Course> findByActiveTrueOrderByCreatedAtDesc();
    
    @Query("SELECT c FROM Course c LEFT JOIN FETCH c.projects WHERE c.id = :id")
    Course findByIdWithProjects(Long id);
    
    long countByActiveTrue();
}
