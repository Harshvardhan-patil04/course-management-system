package com.coursemanagement.repository;


import com.coursemanagement.model.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InstructorRepository extends JpaRepository<Instructor,Long> {
    // Find instructor by email
    Optional<Instructor> findByEmail(String email);

    // Check if email exists
    boolean existsByEmail(String email);

    // Find instructor by name (case-insensitive, partial match)
    Optional<Instructor> findByNameContainingIgnoreCase(String name);
}
