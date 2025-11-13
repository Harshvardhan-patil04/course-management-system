package com.coursemanagement.service;


import com.coursemanagement.model.Course;
import com.coursemanagement.model.Instructor;
import com.coursemanagement.model.Student;
import com.coursemanagement.repository.CourseRepository;
import com.coursemanagement.repository.InstructorRepository;
import com.coursemanagement.repository.StudentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CourseService {

    // We need 3 repositories: courses, instructors, and students
    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;
    private final StudentRepository studentRepository;

    public CourseService(CourseRepository courseRepository,
                         InstructorRepository instructorRepository,
                         StudentRepository studentRepository) {
        this.courseRepository = courseRepository;
        this.instructorRepository = instructorRepository;
        this.studentRepository = studentRepository;
    }

    // Get all courses
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    // Get course by ID
    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    // Get courses by instructor ID
    public List<Course> getCoursesByInstructorId(Long instructorId) {
        return courseRepository.findByInstructorId(instructorId);
    }

    // Search courses by title
    public List<Course> searchCoursesByTitle(String title) {
        return courseRepository.findByTitleContainingIgnoreCase(title);
    }

    // Get courses without instructor
    public List<Course> getCoursesWithoutInstructor() {
        return courseRepository.findByInstructorIsNull();
    }

    // Get popular courses (with minimum students)
    public List<Course> getPopularCourses(long minStudents) {
        return courseRepository.findCoursesWithMinimumStudents(minStudents);
    }

    // Create new course
    public Course createCourse(Course course) {
        return courseRepository.save(course);
    }

    // Update course
    public Course updateCourse(Long id, Course updatedCourse) {
        Course existingCourse = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));

        existingCourse.setTitle(updatedCourse.getTitle());
        existingCourse.setDescription(updatedCourse.getDescription());

        return courseRepository.save(existingCourse);
    }

    // Delete course
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new RuntimeException("Course not found with id: " + id);
        }
        courseRepository.deleteById(id);
    }

    // Assign instructor to course
    @Transactional
    public Course assignInstructorToCourse(Long courseId, Long instructorId) {
        // Find course
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        // Find instructor
        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new RuntimeException("Instructor not found with id: " + instructorId));

        // Assign instructor to course
        course.setInstructor(instructor);

        // Save and return
        return courseRepository.save(course);
    }

    // Enroll student in course
    @Transactional
    public Course enrollStudentInCourse(Long courseId, Long studentId) {
        // Find course
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        // Find student
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + studentId));

        // Check if student already enrolled
        if (course.getStudents().contains(student)) {
            throw new RuntimeException("Student already enrolled in this course");
        }

        // Add student to course
        course.getStudents().add(student);

        // Save course (student will be added to join table)
        return courseRepository.save(course);
    }

    // Remove student from course
    @Transactional
    public Course removeStudentFromCourse(Long courseId, Long studentId) {
        // Find course
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        // Find student
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + studentId));

        // Remove student from course
        course.getStudents().remove(student);

        // Save course
        return courseRepository.save(course);
    }

    // Get students enrolled in a course
    public List<Student> getStudentsInCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));
        return course.getStudents();
    }

    // Count courses taught by instructor
    public long countCoursesByInstructor(Long instructorId) {
        return courseRepository.countByInstructorId(instructorId);
    }
}
