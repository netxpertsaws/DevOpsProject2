package com.netxperts.lms.controller;

import com.netxperts.lms.model.*;
import com.netxperts.lms.security.CustomUserDetails;
import com.netxperts.lms.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final CourseService courseService;
    private final ProjectService projectService;
    private final UserService userService;
    private final ProgressService progressService;
    private final CertificateService certificateService;
    private final EmailService emailService;

    public StudentController(CourseService courseService, ProjectService projectService,
                            UserService userService, ProgressService progressService,
                            CertificateService certificateService, EmailService emailService) {
        this.courseService = courseService;
        this.projectService = projectService;
        this.userService = userService;
        this.progressService = progressService;
        this.certificateService = certificateService;
        this.emailService = emailService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        User student = userService.findById(userDetails.getId()).orElseThrow();
        List<Course> courses = courseService.findAllActiveCourses();
        
        // Calculate progress for each course
        Map<Long, Integer> courseProgress = new HashMap<>();
        for (Course course : courses) {
            int progress = progressService.getCourseProgressPercentage(student, course);
            courseProgress.put(course.getId(), progress);
        }
        
        model.addAttribute("userName", userDetails.getFullName());
        model.addAttribute("courses", courses);
        model.addAttribute("courseProgress", courseProgress);
        model.addAttribute("completedProjects", progressService.countCompletedProjects(student));
        model.addAttribute("certificates", certificateService.getStudentCertificates(student));
        
        return "student/dashboard";
    }

    @GetMapping("/courses/{courseId}")
    public String viewCourse(@PathVariable Long courseId,
                            @AuthenticationPrincipal CustomUserDetails userDetails,
                            Model model) {
        User student = userService.findById(userDetails.getId()).orElseThrow();
        Course course = courseService.findById(courseId).orElseThrow();
        List<Project> projects = projectService.findActiveByCourse(course);
        
        // Get progress for each project
        Map<Long, ProjectProgress> projectProgressMap = new HashMap<>();
        for (Project project : projects) {
            Optional<ProjectProgress> progress = progressService.getProgress(student, project);
            progress.ifPresent(p -> projectProgressMap.put(project.getId(), p));
        }
        
        int overallProgress = progressService.getCourseProgressPercentage(student, course);
        boolean hasCertificate = certificateService.existsForStudentAndCourse(student, course);
        
        model.addAttribute("course", course);
        model.addAttribute("projects", projects);
        model.addAttribute("progressMap", projectProgressMap);
        model.addAttribute("overallProgress", overallProgress);
        model.addAttribute("hasCertificate", hasCertificate);
        model.addAttribute("adminEmail", emailService.getAdminEmail());
        
        return "student/course-view";
    }

    @GetMapping("/courses/{courseId}/projects/{projectId}")
    public String viewProject(@PathVariable Long courseId,
                             @PathVariable Long projectId,
                             @AuthenticationPrincipal CustomUserDetails userDetails,
                             Model model) {
        User student = userService.findById(userDetails.getId()).orElseThrow();
        Course course = courseService.findById(courseId).orElseThrow();
        Project project = projectService.findById(projectId).orElseThrow();
        
        // Get or create progress record
        ProjectProgress progress = progressService.getOrCreateProgress(student, project);
        
        // Get all projects for navigation
        List<Project> allProjects = projectService.findActiveByCourse(course);
        int currentIndex = -1;
        for (int i = 0; i < allProjects.size(); i++) {
            if (allProjects.get(i).getId().equals(projectId)) {
                currentIndex = i;
                break;
            }
        }
        
        Project prevProject = currentIndex > 0 ? allProjects.get(currentIndex - 1) : null;
        Project nextProject = currentIndex < allProjects.size() - 1 ? allProjects.get(currentIndex + 1) : null;
        
        model.addAttribute("course", course);
        model.addAttribute("project", project);
        model.addAttribute("progress", progress);
        model.addAttribute("prevProject", prevProject);
        model.addAttribute("nextProject", nextProject);
        model.addAttribute("adminEmail", emailService.getAdminEmail());
        
        return "student/project-view";
    }

    // =============== PROGRESS TRACKING ===============

    @PostMapping("/progress/video/{projectId}")
    @ResponseBody
    public Map<String, Object> markVideoWatched(@PathVariable Long projectId,
                                                @AuthenticationPrincipal CustomUserDetails userDetails) {
        User student = userService.findById(userDetails.getId()).orElseThrow();
        Project project = projectService.findById(projectId).orElseThrow();
        progressService.markVideoWatched(student, project);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("progress", progressService.getCourseProgressPercentage(student, project.getCourse()));
        return response;
    }

    @PostMapping("/progress/ppt/{projectId}")
    @ResponseBody
    public Map<String, Object> markPptViewed(@PathVariable Long projectId,
                                             @AuthenticationPrincipal CustomUserDetails userDetails) {
        User student = userService.findById(userDetails.getId()).orElseThrow();
        Project project = projectService.findById(projectId).orElseThrow();
        progressService.markPptViewed(student, project);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("progress", progressService.getCourseProgressPercentage(student, project.getCourse()));
        return response;
    }

    @PostMapping("/progress/notes/{projectId}")
    @ResponseBody
    public Map<String, Object> markNotesRead(@PathVariable Long projectId,
                                             @AuthenticationPrincipal CustomUserDetails userDetails) {
        User student = userService.findById(userDetails.getId()).orElseThrow();
        Project project = projectService.findById(projectId).orElseThrow();
        progressService.markNotesRead(student, project);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("progress", progressService.getCourseProgressPercentage(student, project.getCourse()));
        return response;
    }

    @PostMapping("/progress/assignment/{projectId}")
    @ResponseBody
    public Map<String, Object> markAssignmentCompleted(@PathVariable Long projectId,
                                                       @AuthenticationPrincipal CustomUserDetails userDetails) {
        User student = userService.findById(userDetails.getId()).orElseThrow();
        Project project = projectService.findById(projectId).orElseThrow();
        progressService.markAssignmentCompleted(student, project);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("progress", progressService.getCourseProgressPercentage(student, project.getCourse()));
        return response;
    }

    // =============== CERTIFICATES ===============

    @GetMapping("/certificates")
    public String viewCertificates(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        User student = userService.findById(userDetails.getId()).orElseThrow();
        model.addAttribute("certificates", certificateService.getStudentCertificates(student));
        return "student/certificates";
    }

    @GetMapping("/certificates/{id}")
    public String viewCertificate(@PathVariable Long id,
                                 @AuthenticationPrincipal CustomUserDetails userDetails,
                                 Model model) {
        Certificate certificate = certificateService.findById(id).orElseThrow();
        
        // Verify this certificate belongs to the current student
        if (!certificate.getStudent().getId().equals(userDetails.getId())) {
            return "redirect:/student/certificates";
        }
        
        model.addAttribute("certificate", certificate);
        return "student/certificate-view";
    }

    // =============== CONTACT ADMIN ===============

    @PostMapping("/contact")
    public String contactAdmin(@RequestParam String subject,
                              @RequestParam String message,
                              @AuthenticationPrincipal CustomUserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        try {
            emailService.sendContactEmail(
                userDetails.getFullName(),
                userDetails.getEmail(),
                subject,
                message
            );
            redirectAttributes.addFlashAttribute("success", "Message sent to admin successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to send message. Please email directly to: " + emailService.getAdminEmail());
        }
        return "redirect:/student/dashboard";
    }

    @PostMapping("/assignment-query/{projectId}")
    public String sendAssignmentQuery(@PathVariable Long projectId,
                                     @RequestParam String question,
                                     @AuthenticationPrincipal CustomUserDetails userDetails,
                                     RedirectAttributes redirectAttributes) {
        try {
            Project project = projectService.findById(projectId).orElseThrow();
            emailService.sendAssignmentQuery(
                userDetails.getFullName(),
                userDetails.getEmail(),
                project.getTitle(),
                question
            );
            redirectAttributes.addFlashAttribute("success", "Your question has been sent to the admin!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to send question. Please email directly to: " + emailService.getAdminEmail());
        }
        return "redirect:/student/courses/" + projectService.findById(projectId).get().getCourse().getId() + "/projects/" + projectId;
    }
}
