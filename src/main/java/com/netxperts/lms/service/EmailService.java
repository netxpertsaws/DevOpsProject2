package com.netxperts.lms.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${admin.email}")
    private String adminEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendContactEmail(String studentName, String studentEmail, String subject, String message) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(studentEmail);
            mailMessage.setTo(adminEmail);
            mailMessage.setSubject("[NetXperts LMS] " + subject);
            mailMessage.setText(
                "Student Contact Request\n\n" +
                "From: " + studentName + "\n" +
                "Email: " + studentEmail + "\n\n" +
                "Message:\n" + message
            );
            
            mailSender.send(mailMessage);
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    public void sendAssignmentQuery(String studentName, String studentEmail, 
                                    String projectTitle, String question) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(studentEmail);
            mailMessage.setTo(adminEmail);
            mailMessage.setSubject("[NetXperts LMS] Assignment Query - " + projectTitle);
            mailMessage.setText(
                "Assignment Query\n\n" +
                "Student: " + studentName + "\n" +
                "Email: " + studentEmail + "\n" +
                "Project: " + projectTitle + "\n\n" +
                "Question:\n" + question
            );
            
            mailSender.send(mailMessage);
        } catch (Exception e) {
            System.err.println("Failed to send assignment query email: " + e.getMessage());
        }
    }

    public void sendCertificateNotification(String studentName, String studentEmail, 
                                           String courseName, String certificateNumber) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setTo(studentEmail);
            mailMessage.setSubject("Congratulations! Course Completion Certificate - NetXperts");
            mailMessage.setText(
                "Dear " + studentName + ",\n\n" +
                "Congratulations on completing the course: " + courseName + "!\n\n" +
                "Your certificate number is: " + certificateNumber + "\n\n" +
                "You can download your certificate from your dashboard.\n\n" +
                "Best regards,\n" +
                "NetXperts Team"
            );
            
            mailSender.send(mailMessage);
        } catch (Exception e) {
            System.err.println("Failed to send certificate notification: " + e.getMessage());
        }
    }

    public String getAdminEmail() {
        return adminEmail;
    }
}
