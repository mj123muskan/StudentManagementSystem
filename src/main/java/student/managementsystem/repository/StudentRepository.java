package student.managementsystem.repository;

import student.managementsystem.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);

    // Paginated reads use the inherited findAll(Pageable). The subjects collection
    // is loaded lazily and batched (see Student#subjects @BatchSize), so DB-level
    // pagination (LIMIT/OFFSET) is preserved without an in-memory collection fetch.
}
