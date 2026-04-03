package com.netxperts.lms.repository;

import com.netxperts.lms.model.Project;
import com.netxperts.lms.model.ProjectProgress;
import com.netxperts.lms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectProgressRepository extends JpaRepository<ProjectProgress, Long> {
    
    Optional<ProjectProgress> findByStudentAndProject(User student, Project project);
    
    List<ProjectProgress> findByStudent(User student);
    
    List<ProjectProgress> findByStudentAndCompletedTrue(User student);
    
    @Query("SELECT pp FROM ProjectProgress pp WHERE pp.student = :student AND pp.project.course.id = :courseId")
    List<ProjectProgress> findByStudentAndCourseId(@Param("student") User student, @Param("courseId") Long courseId);
    
    @Query("SELECT COUNT(pp) FROM ProjectProgress pp WHERE pp.student = :student AND pp.project.course.id = :courseId AND pp.completed = true")
    long countCompletedByStudentAndCourseId(@Param("student") User student, @Param("courseId") Long courseId);
    
    @Query("SELECT COUNT(pp) FROM ProjectProgress pp WHERE pp.student.id = :studentId AND pp.completed = true")
    long countCompletedProjectsByStudent(@Param("studentId") Long studentId);
    
    boolean existsByStudentAndProjectAndCompletedTrue(User student, Project project);
}
