package com.netxperts.lms.controller;

import com.netxperts.lms.model.Course;
import com.netxperts.lms.model.Project;
import com.netxperts.lms.model.User;
import com.netxperts.lms.security.CustomUserDetails;
import com.netxperts.lms.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CourseService courseService;
    private final ProjectService projectService;
    private final UserService userService;
    private final GoogleDriveService driveService;

    public AdminController(CourseService courseService, ProjectService projectService,
                          UserService userService, GoogleDriveService driveService) {
        this.courseService = courseService;
        this.projectService = projectService;
        this.userService = userService;
        this.driveService = driveService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("userName", userDetails.getFullName());
        model.addAttribute("totalCourses", courseService.countActiveCourses());
        model.addAttribute("totalStudents", userService.countStudents());
        model.addAttribute("courses", courseService.findAllCourses());
        model.addAttribute("students", userService.findAllStudents());
        return "admin/dashboard";
    }

    // =============== COURSE MANAGEMENT ===============

    @GetMapping("/courses")
    public String listCourses(Model model) {
        model.addAttribute("courses", courseService.findAllCourses());
        return "admin/courses";
    }

    @GetMapping("/courses/new")
    public String newCourseForm(Model model) {
        model.addAttribute("course", new Course());
        return "admin/course-form";
    }

    @PostMapping("/courses/save")
    public String saveCourse(@RequestParam String title,
                            @RequestParam String description,
                            @RequestParam(required = false) String thumbnailUrl,
                            @RequestParam int durationHours,
                            @AuthenticationPrincipal CustomUserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        try {
            User admin = userService.findById(userDetails.getId()).orElseThrow();
            courseService.createCourse(title, description, thumbnailUrl, durationHours, admin);
            redirectAttributes.addFlashAttribute("success", "Course created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create course: " + e.getMessage());
        }
        return "redirect:/admin/courses";
    }

    @GetMapping("/courses/{id}/edit")
    public String editCourseForm(@PathVariable Long id, Model model) {
        Optional<Course> course = courseService.findById(id);
        if (course.isPresent()) {
            model.addAttribute("course", course.get());
            return "admin/course-form";
        }
        return "redirect:/admin/courses";
    }

    @PostMapping("/courses/{id}/update")
    public String updateCourse(@PathVariable Long id,
                              @RequestParam String title,
                              @RequestParam String description,
                              @RequestParam(required = false) String thumbnailUrl,
                              @RequestParam int durationHours,
                              RedirectAttributes redirectAttributes) {
        try {
            Course course = courseService.findById(id).orElseThrow();
            course.setTitle(title);
            course.setDescription(description);
            course.setThumbnailUrl(thumbnailUrl);
            course.setDurationHours(durationHours);
            courseService.updateCourse(course);
            redirectAttributes.addFlashAttribute("success", "Course updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update course: " + e.getMessage());
        }
        return "redirect:/admin/courses";
    }

    @PostMapping("/courses/{id}/toggle")
    public String toggleCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        courseService.toggleCourseStatus(id);
        redirectAttributes.addFlashAttribute("success", "Course status updated!");
        return "redirect:/admin/courses";
    }

    @PostMapping("/courses/{id}/delete")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            courseService.deleteCourse(id);
            redirectAttributes.addFlashAttribute("success", "Course deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete course: " + e.getMessage());
        }
        return "redirect:/admin/courses";
    }

    // =============== PROJECT MANAGEMENT ===============

    @GetMapping("/courses/{courseId}/projects")
    public String listProjects(@PathVariable Long courseId, Model model) {
        Course course = courseService.findById(courseId).orElseThrow();
        model.addAttribute("course", course);
        model.addAttribute("projects", projectService.findByCourseId(courseId));
        return "admin/projects";
    }

    @GetMapping("/courses/{courseId}/projects/new")
    public String newProjectForm(@PathVariable Long courseId, Model model) {
        Course course = courseService.findById(courseId).orElseThrow();
        model.addAttribute("course", course);
        model.addAttribute("project", new Project());
        model.addAttribute("nextOrder", projectService.getNextOrderIndex(course));
        return "admin/project-form";
    }

    @PostMapping("/courses/{courseId}/projects/save")
    public String saveProject(@PathVariable Long courseId,
                             @RequestParam String title,
                             @RequestParam String description,
                             @RequestParam int orderIndex,
                             @RequestParam(required = false) String videoUrl,
                             @RequestParam(required = false) String pptUrl,
                             @RequestParam(required = false) String notesUrl,
                             @RequestParam(required = false) String shortNotes,
                             @RequestParam(required = false) String assignmentTitle,
                             @RequestParam(required = false) String assignmentDescription,
                             @RequestParam(required = false) String assignmentUrl,
                             @RequestParam(required = false) String thumbnailUrl,
                             @RequestParam(defaultValue = "0") int durationMinutes,
                             RedirectAttributes redirectAttributes) {
        try {
            Course course = courseService.findById(courseId).orElseThrow();
            Project project = projectService.createProject(course, title, description, orderIndex);
            
            // Set Google Drive URLs (or direct URLs)
            project.setVideoUrl(videoUrl);
            project.setPptUrl(pptUrl);
            project.setNotesUrl(notesUrl);
            project.setShortNotes(shortNotes);
            project.setAssignmentTitle(assignmentTitle);
            project.setAssignmentDescription(assignmentDescription);
            project.setAssignmentUrl(assignmentUrl);
            project.setThumbnailUrl(thumbnailUrl);
            project.setDurationMinutes(durationMinutes);
            
            // Extract Drive IDs if URLs are Google Drive links
            if (videoUrl != null && videoUrl.contains("drive.google.com")) {
                project.setVideoDriveId(extractDriveId(videoUrl));
            }
            if (pptUrl != null && pptUrl.contains("drive.google.com")) {
                project.setPptDriveId(extractDriveId(pptUrl));
            }
            if (notesUrl != null && notesUrl.contains("drive.google.com")) {
                project.setNotesDriveId(extractDriveId(notesUrl));
            }
            if (assignmentUrl != null && assignmentUrl.contains("drive.google.com")) {
                project.setAssignmentDriveId(extractDriveId(assignmentUrl));
            }
            
            projectService.updateProject(project);
            redirectAttributes.addFlashAttribute("success", "Project created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create project: " + e.getMessage());
        }
        return "redirect:/admin/courses/" + courseId + "/projects";
    }

    @GetMapping("/courses/{courseId}/projects/{projectId}/edit")
    public String editProjectForm(@PathVariable Long courseId, @PathVariable Long projectId, Model model) {
        Course course = courseService.findById(courseId).orElseThrow();
        Project project = projectService.findById(projectId).orElseThrow();
        model.addAttribute("course", course);
        model.addAttribute("project", project);
        return "admin/project-form";
    }

    @PostMapping("/courses/{courseId}/projects/{projectId}/update")
    public String updateProject(@PathVariable Long courseId,
                               @PathVariable Long projectId,
                               @RequestParam String title,
                               @RequestParam String description,
                               @RequestParam int orderIndex,
                               @RequestParam(required = false) String videoUrl,
                               @RequestParam(required = false) String pptUrl,
                               @RequestParam(required = false) String notesUrl,
                               @RequestParam(required = false) String shortNotes,
                               @RequestParam(required = false) String assignmentTitle,
                               @RequestParam(required = false) String assignmentDescription,
                               @RequestParam(required = false) String assignmentUrl,
                               @RequestParam(required = false) String thumbnailUrl,
                               @RequestParam(defaultValue = "0") int durationMinutes,
                               RedirectAttributes redirectAttributes) {
        try {
            Project project = projectService.findById(projectId).orElseThrow();
            project.setTitle(title);
            project.setDescription(description);
            project.setOrderIndex(orderIndex);
            project.setVideoUrl(videoUrl);
            project.setPptUrl(pptUrl);
            project.setNotesUrl(notesUrl);
            project.setShortNotes(shortNotes);
            project.setAssignmentTitle(assignmentTitle);
            project.setAssignmentDescription(assignmentDescription);
            project.setAssignmentUrl(assignmentUrl);
            project.setThumbnailUrl(thumbnailUrl);
            project.setDurationMinutes(durationMinutes);
            
            // Update Drive IDs
            if (videoUrl != null && videoUrl.contains("drive.google.com")) {
                project.setVideoDriveId(extractDriveId(videoUrl));
            }
            if (pptUrl != null && pptUrl.contains("drive.google.com")) {
                project.setPptDriveId(extractDriveId(pptUrl));
            }
            if (notesUrl != null && notesUrl.contains("drive.google.com")) {
                project.setNotesDriveId(extractDriveId(notesUrl));
            }
            if (assignmentUrl != null && assignmentUrl.contains("drive.google.com")) {
                project.setAssignmentDriveId(extractDriveId(assignmentUrl));
            }
            
            projectService.updateProject(project);
            redirectAttributes.addFlashAttribute("success", "Project updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update project: " + e.getMessage());
        }
        return "redirect:/admin/courses/" + courseId + "/projects";
    }

    @PostMapping("/courses/{courseId}/projects/{projectId}/delete")
    public String deleteProject(@PathVariable Long courseId, @PathVariable Long projectId,
                               RedirectAttributes redirectAttributes) {
        try {
            projectService.deleteProject(projectId);
            redirectAttributes.addFlashAttribute("success", "Project deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete project: " + e.getMessage());
        }
        return "redirect:/admin/courses/" + courseId + "/projects";
    }

    // =============== STUDENT MANAGEMENT ===============

    @GetMapping("/students")
    public String listStudents(Model model) {
        model.addAttribute("students", userService.findAllStudents());
        return "admin/students";
    }

    @PostMapping("/students/{id}/toggle")
    public String toggleStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.toggleUserStatus(id);
        redirectAttributes.addFlashAttribute("success", "Student status updated!");
        return "redirect:/admin/students";
    }

    // Helper method to extract Google Drive file ID from URL
    private String extractDriveId(String url) {
        if (url == null) return null;
        
        // Handle different Google Drive URL formats
        // Format 1: https://drive.google.com/file/d/FILE_ID/view
        // Format 2: https://drive.google.com/open?id=FILE_ID
        // Format 3: https://docs.google.com/presentation/d/FILE_ID/edit
        
        if (url.contains("/d/")) {
            int start = url.indexOf("/d/") + 3;
            int end = url.indexOf("/", start);
            if (end == -1) end = url.length();
            return url.substring(start, end);
        } else if (url.contains("id=")) {
            int start = url.indexOf("id=") + 3;
            int end = url.indexOf("&", start);
            if (end == -1) end = url.length();
            return url.substring(start, end);
        }
        
        return url; // Return as-is if not a recognized format
    }
}
