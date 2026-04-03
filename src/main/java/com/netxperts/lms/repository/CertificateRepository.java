package com.netxperts.lms.repository;

import com.netxperts.lms.model.Certificate;
import com.netxperts.lms.model.Course;
import com.netxperts.lms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    
    List<Certificate> findByStudent(User student);
    
    Optional<Certificate> findByStudentAndCourse(User student, Course course);
    
    Optional<Certificate> findByCertificateNumber(String certificateNumber);
    
    Optional<Certificate> findByVerificationCode(String verificationCode);
    
    boolean existsByStudentAndCourse(User student, Course course);
    
    long countByStudent(User student);
}
