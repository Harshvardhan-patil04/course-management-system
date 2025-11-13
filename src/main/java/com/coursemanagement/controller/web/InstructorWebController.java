package com.coursemanagement.controller.web;

import com.coursemanagement.model.Instructor;
import com.coursemanagement.service.CourseService;
import com.coursemanagement.service.InstructorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/instructors")
public class InstructorWebController {

    private final InstructorService instructorService;
    private final CourseService courseService;

    public InstructorWebController(InstructorService instructorService, CourseService courseService) {
        this.instructorService = instructorService;
        this.courseService = courseService;
    }

    // Show all instructors
    @GetMapping
    public String listInstructors(Model model) {
        model.addAttribute("instructors", instructorService.getAllInstructors());
        return "instructors/list";
    }

    // Show add instructor form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("instructor", new Instructor());
        model.addAttribute("isEdit", false);
        return "instructors/form";
    }

    // Show edit instructor form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return instructorService.getInstructorById(id)
                .map(instructor -> {
                    model.addAttribute("instructor", instructor);
                    model.addAttribute("isEdit", true);
                    return "instructors/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Instructor not found!");
                    return "redirect:/instructors";
                });
    }

    // Save instructor (create or update)
    @PostMapping("/save")
    public String saveInstructor(@ModelAttribute Instructor instructor,
                                 RedirectAttributes redirectAttributes) {
        try {
            if (instructor.getId() == null) {
                instructorService.createInstructor(instructor);
                redirectAttributes.addFlashAttribute("success", "Instructor added successfully!");
            } else {
                instructorService.updateInstructor(instructor.getId(), instructor);
                redirectAttributes.addFlashAttribute("success", "Instructor updated successfully!");
            }
            return "redirect:/instructors";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/instructors/add";
        }
    }

    // Delete instructor
    @GetMapping("/delete/{id}")
    public String deleteInstructor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            instructorService.deleteInstructor(id);
            redirectAttributes.addFlashAttribute("success", "Instructor deleted successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/instructors";
    }

    // View instructor details
    @GetMapping("/view/{id}")
    public String viewInstructor(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return instructorService.getInstructorById(id)
                .map(instructor -> {
                    model.addAttribute("instructor", instructor);
                    // Get courses taught by this instructor
                    model.addAttribute("courses", courseService.getCoursesByInstructorId(id));
                    return "instructors/view";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Instructor not found!");
                    return "redirect:/instructors";
                });
    }
}