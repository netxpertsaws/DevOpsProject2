package com.netxperts.lms.service;

import com.netxperts.lms.model.Certificate;
import com.netxperts.lms.model.Course;
import com.netxperts.lms.model.User;
import com.netxperts.lms.repository.CertificateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CertificateService {

    private final CertificateRepository certificateRepository;

    public CertificateService(CertificateRepository certificateRepository) {
        this.certificateRepository = certificateRepository;
    }

    public Certificate generateCertificate(User student, Course course) {
        // Check if certificate already exists
        Optional<Certificate> existing = certificateRepository.findByStudentAndCourse(student, course);
        if (existing.isPresent()) {
            return existing.get();
        }

        Certificate certificate = new Certificate();
        certificate.setStudent(student);
        certificate.setCourse(course);
        
        return certificateRepository.save(certificate);
    }

    public List<Certificate> getStudentCertificates(User student) {
        return certificateRepository.findByStudent(student);
    }

    public Optional<Certificate> findById(Long id) {
        return certificateRepository.findById(id);
    }

    public Optional<Certificate> findByCertificateNumber(String certificateNumber) {
        return certificateRepository.findByCertificateNumber(certificateNumber);
    }

    public Optional<Certificate> findByVerificationCode(String verificationCode) {
        return certificateRepository.findByVerificationCode(verificationCode);
    }

    public boolean existsForStudentAndCourse(User student, Course course) {
        return certificateRepository.existsByStudentAndCourse(student, course);
    }

    public Optional<Certificate> getStudentCertificateForCourse(User student, Course course) {
        return certificateRepository.findByStudentAndCourse(student, course);
    }

    public long countStudentCertificates(User student) {
        return certificateRepository.countByStudent(student);
    }
}
