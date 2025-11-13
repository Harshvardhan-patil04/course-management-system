package com.coursemanagement.controller.web;

import com.coursemanagement.service.CourseService;
import com.coursemanagement.service.InstructorService;
import com.coursemanagement.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final StudentService studentService;
    private final InstructorService instructorService;
    private final CourseService courseService;

    public HomeController(StudentService studentService,
                          InstructorService instructorService,
                          CourseService courseService) {
        this.studentService = studentService;
        this.instructorService = instructorService;
        this.courseService = courseService;
    }

    // Home page
    @GetMapping("/")
    public String home(Model model) {
        // Add statistics to the page
        model.addAttribute("studentCount", studentService.countStudents());
        model.addAttribute("instructorCount", instructorService.countInstructors());
        model.addAttribute("courseCount", courseService.getAllCourses().size());

        return "index";  // Returns index.html template
    }
}