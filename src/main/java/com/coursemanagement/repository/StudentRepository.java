package com.coursemanagement.repository;

import com.coursemanagement.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student,Long> {

    // Custom method to find student by email
    // Spring automatically creates the implementation!
    Optional<Student> findByEmail(String email);

    // Custom method to check if email exists
    boolean existsByEmail(String email);

}
