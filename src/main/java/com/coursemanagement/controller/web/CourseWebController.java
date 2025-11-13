package com.coursemanagement.controller.web;

import com.coursemanagement.model.Course;
import com.coursemanagement.service.CourseService;
import com.coursemanagement.service.InstructorService;
import com.coursemanagement.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/courses")
public class CourseWebController {

    private final CourseService courseService;
    private final InstructorService instructorService;
    private final StudentService studentService;

    public CourseWebController(CourseService courseService,
                               InstructorService instructorService,
                               StudentService studentService) {
        this.courseService = courseService;
        this.instructorService = instructorService;
        this.studentService = studentService;
    }

    @GetMapping
    public String listCourses(Model model) {
        model.addAttribute("courses", courseService.getAllCourses());
        return "courses/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("course", new Course());
        model.addAttribute("instructors", instructorService.getAllInstructors());
        model.addAttribute("isEdit", false);
        return "courses/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return courseService.getCourseById(id)
                .map(course -> {
                    model.addAttribute("course", course);
                    model.addAttribute("instructors", instructorService.getAllInstructors());
                    model.addAttribute("isEdit", true);
                    return "courses/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Course not found!");
                    return "redirect:/courses";
                });
    }

    @PostMapping("/save")
    public String saveCourse(@ModelAttribute Course course,
                             @RequestParam(required = false) Long instructorId,
                             RedirectAttributes redirectAttributes) {
        try {
            if (course.getId() == null) {
                Course savedCourse = courseService.createCourse(course);
                if (instructorId != null) {
                    courseService.assignInstructorToCourse(savedCourse.getId(), instructorId);
                }
                redirectAttributes.addFlashAttribute("success", "Course added successfully!");
            } else {
                courseService.updateCourse(course.getId(), course);
                if (instructorId != null) {
                    courseService.assignInstructorToCourse(course.getId(), instructorId);
                }
                redirectAttributes.addFlashAttribute("success", "Course updated successfully!");
            }
            return "redirect:/courses";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/courses/add";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            courseService.deleteCourse(id);
            redirectAttributes.addFlashAttribute("success", "Course deleted successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/courses";
    }

    @GetMapping("/view/{id}")
    public String viewCourse(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return courseService.getCourseById(id)
                .map(course -> {
                    model.addAttribute("course", course);
                    model.addAttribute("allStudents", studentService.getAllStudents());
                    model.addAttribute("allInstructors", instructorService.getAllInstructors());
                    return "courses/view";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Course not found!");
                    return "redirect:/courses";
                });
    }

    // ✅ THIS IS THE KEY METHOD - Accepts studentId as form parameter
    @PostMapping("/{courseId}/enroll")
    public String enrollStudent(@PathVariable Long courseId,
                                @RequestParam Long studentId,
                                RedirectAttributes redirectAttributes) {
        try {
            courseService.enrollStudentInCourse(courseId, studentId);
            redirectAttributes.addFlashAttribute("success", "Student enrolled successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/courses/view/" + courseId;
    }

    // ✅ Remove student - using POST
    @PostMapping("/{courseId}/remove/{studentId}")
    public String removeStudent(@PathVariable Long courseId,
                                @PathVariable Long studentId,
                                RedirectAttributes redirectAttributes) {
        try {
            courseService.removeStudentFromCourse(courseId, studentId);
            redirectAttributes.addFlashAttribute("success", "Student removed successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/courses/view/" + courseId;
    }
}