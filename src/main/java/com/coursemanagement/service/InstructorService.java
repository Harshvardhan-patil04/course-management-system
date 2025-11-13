package com.coursemanagement.service;

import com.coursemanagement.model.Instructor;
import com.coursemanagement.repository.InstructorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InstructorService {

    private final InstructorRepository instructorRepository;

    public InstructorService(InstructorRepository instructorRepository) {
        this.instructorRepository = instructorRepository;
    }

    // Get all instructors
    public List<Instructor> getAllInstructors() {
        return instructorRepository.findAll();
    }

    // Get instructor by ID
    public Optional<Instructor> getInstructorById(Long id) {
        return instructorRepository.findById(id);
    }

    // Get instructor by email
    public Optional<Instructor> getInstructorByEmail(String email) {
        return instructorRepository.findByEmail(email);
    }

    // Search instructor by name
    public Optional<Instructor> searchInstructorByName(String name) {
        return instructorRepository.findByNameContainingIgnoreCase(name);
    }

    // Create new instructor
    public Instructor createInstructor(Instructor instructor) {
        if (instructorRepository.existsByEmail(instructor.getEmail())) {
            throw new RuntimeException("Email already exists: " + instructor.getEmail());
        }
        return instructorRepository.save(instructor);
    }

    // Update instructor
    public Instructor updateInstructor(Long id, Instructor updatedInstructor) {
        Instructor existingInstructor = instructorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Instructor not found with id: " + id));

        if (!existingInstructor.getEmail().equals(updatedInstructor.getEmail())
                && instructorRepository.existsByEmail(updatedInstructor.getEmail())) {
            throw new RuntimeException("Email already exists: " + updatedInstructor.getEmail());
        }

        existingInstructor.setName(updatedInstructor.getName());
        existingInstructor.setEmail(updatedInstructor.getEmail());

        return instructorRepository.save(existingInstructor);
    }

    // Delete instructor
    public void deleteInstructor(Long id) {
        if (!instructorRepository.existsById(id)) {
            throw new RuntimeException("Instructor not found with id: " + id);
        }
        // Note: This will also delete all courses taught by this instructor
        // because of cascade = CascadeType.ALL
        instructorRepository.deleteById(id);
    }

    // Check if instructor exists
    public boolean existsById(Long id) {
        return instructorRepository.existsById(id);
    }

    // Count total instructors
    public long countInstructors() {
        return instructorRepository.count();
    }
}
