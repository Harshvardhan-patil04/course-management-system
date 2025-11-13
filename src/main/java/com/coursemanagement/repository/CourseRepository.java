package com.coursemanagement.repository;

import com.coursemanagement.model.Course;
import com.coursemanagement.model.Instructor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course,Long> {

    // Find all courses taught by a specific instructor
    @EntityGraph(attributePaths = {"instructor", "students"})
    List<Course> findByInstructor(Instructor instructor);

    // Find courses by instructor ID (more efficient)
    @EntityGraph(attributePaths = {"instructor", "students"})
    List<Course> findByInstructorId(Long instructorId);

    // Search courses by title (case-insensitive, partial match)
    @EntityGraph(attributePaths = {"instructor", "students"})
    List<Course> findByTitleContainingIgnoreCase(String title);

    @EntityGraph(attributePaths = {"students"})
    // Find courses with no instructor assigned
    List<Course> findByInstructorIsNull();

    // Count courses taught by an instructor
    long countByInstructorId(Long instructorId);

    // Custom JPQL query - find courses with minimum number of students
    @Query("SELECT c FROM Course c LEFT JOIN c.students s GROUP BY c HAVING COUNT(s) >= :minStudents")
    @EntityGraph(attributePaths = {"instructor", "students"})
    List<Course> findCoursesWithMinimumStudents(@Param("minStudents") long minStudents);

    // Override findAll to always fetch students
    @Override
    @EntityGraph(attributePaths = {"instructor", "students"})
    List<Course> findAll();

    // Override findById to always fetch students
    @Override
    @EntityGraph(attributePaths = {"instructor", "students"})
    Optional<Course> findById(Long id);

}
