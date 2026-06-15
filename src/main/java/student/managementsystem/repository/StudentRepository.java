package student.managementsystem.repository;

import student.managementsystem.entity.Student;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);

    /**
     * Fetches all students with their subjects eagerly loaded in a single query
     * to avoid the N+1 problem when building the student-with-subjects view.
     */
    @Override
    @EntityGraph(attributePaths = "subjects")
    List<Student> findAll();
}
