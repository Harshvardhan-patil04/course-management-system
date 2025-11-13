package com.coursemanagement.controller;

import com.coursemanagement.model.Course;
import com.coursemanagement.model.Student;
import com.coursemanagement.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // GET /api/courses - Get all courses
    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        List<Course> courses = courseService.getAllCourses();
        return ResponseEntity.ok(courses);
    }

    // GET /api/courses/1 - Get course by ID
    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        return courseService.getCourseById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/courses/instructor/1 - Get courses by instructor ID
    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<List<Course>> getCoursesByInstructor(@PathVariable Long instructorId) {
        List<Course> courses = courseService.getCoursesByInstructorId(instructorId);
        return ResponseEntity.ok(courses);
    }

    // GET /api/courses/search/java - Search courses by title
    @GetMapping("/search/{title}")
    public ResponseEntity<List<Course>> searchCoursesByTitle(@PathVariable String title) {
        List<Course> courses = courseService.searchCoursesByTitle(title);
        return ResponseEntity.ok(courses);
    }

    // GET /api/courses/unassigned - Get courses without instructor
    @GetMapping("/unassigned")
    public ResponseEntity<List<Course>> getCoursesWithoutInstructor() {
        List<Course> courses = courseService.getCoursesWithoutInstructor();
        return ResponseEntity.ok(courses);
    }

    // GET /api/courses/popular/5 - Get courses with at least 5 students
    @GetMapping("/popular/{minStudents}")
    public ResponseEntity<List<Course>> getPopularCourses(@PathVariable long minStudents) {
        List<Course> courses = courseService.getPopularCourses(minStudents);
        return ResponseEntity.ok(courses);
    }

    // POST /api/courses - Create new course
    @PostMapping
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        Course createdCourse = courseService.createCourse(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCourse);
    }

    // PUT /api/courses/1 - Update course
    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestBody Course course) {
        try {
            Course updatedCourse = courseService.updateCourse(id, course);
            return ResponseEntity.ok(updatedCourse);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE /api/courses/1 - Delete course
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        try {
            courseService.deleteCourse(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // POST /api/courses/1/assign-instructor/2 - Assign instructor to course
    @PostMapping("/{courseId}/assign-instructor/{instructorId}")
    public ResponseEntity<Course> assignInstructor(
            @PathVariable Long courseId,
            @PathVariable Long instructorId) {
        try {
            Course course = courseService.assignInstructorToCourse(courseId, instructorId);
            return ResponseEntity.ok(course);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // POST /api/courses/1/enroll/2 - Enroll student in course
    @PostMapping("/{courseId}/enroll/{studentId}")
    public ResponseEntity<Course> enrollStudent(
            @PathVariable Long courseId,
            @PathVariable Long studentId) {
        try {
            Course course = courseService.enrollStudentInCourse(courseId, studentId);
            return ResponseEntity.ok(course);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // DELETE /api/courses/1/remove/2 - Remove student from course
    @DeleteMapping("/{courseId}/remove/{studentId}")
    public ResponseEntity<Course> removeStudent(
            @PathVariable Long courseId,
            @PathVariable Long studentId) {
        try {
            Course course = courseService.removeStudentFromCourse(courseId, studentId);
            return ResponseEntity.ok(course);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // GET /api/courses/1/students - Get students enrolled in course
    @GetMapping("/{courseId}/students")
    public ResponseEntity<List<Student>> getStudentsInCourse(@PathVariable Long courseId) {
        try {
            List<Student> students = courseService.getStudentsInCourse(courseId);
            return ResponseEntity.ok(students);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
