package com.coursemanagement.service;

import com.coursemanagement.model.Student;
import com.coursemanagement.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {
    // Repository to access database
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository){
        this.studentRepository=studentRepository;
    }

    // Get all students
    public List<Student>getAllStudents(){
        return studentRepository.findAll();
    }

     // Get student by ID
    public Optional<Student> getStudentById(Long id){
        return  studentRepository.findById(id);
    }

    // Get student by email
    public Optional<Student> getStudentByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    // Create new student
    public Student createStudent(Student student) {
        // Business Rule: Check if email already exists
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new RuntimeException("Email already exists: " + student.getEmail());
        }

        // Save and return
        return studentRepository.save(student);
    }

    // Update existing student
    public Student updateStudent(Long id, Student updatedStudent) {
        // Step 1: Find existing student
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));

        // Step 2: Check if new email is already taken by another student
        if (!existingStudent.getEmail().equals(updatedStudent.getEmail())
                && studentRepository.existsByEmail(updatedStudent.getEmail())) {
            throw new RuntimeException("Email already exists: " + updatedStudent.getEmail());
        }

        // Step 3: Update fields
        existingStudent.setName(updatedStudent.getName());
        existingStudent.setEmail(updatedStudent.getEmail());

        // Step 4: Save and return
        return studentRepository.save(existingStudent);
    }

    // Delete student
    public void deleteStudent(Long id) {
        // Check if student exists
        if (!studentRepository.existsById(id)) {
            throw new RuntimeException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }

    // Check if student exists
    public boolean existsById(Long id) {
        return studentRepository.existsById(id);
    }

    // Count total students
    public long countStudents() {
        return studentRepository.count();
    }
}
