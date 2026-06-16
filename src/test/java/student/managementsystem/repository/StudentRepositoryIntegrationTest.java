package student.managementsystem.repository;

import student.managementsystem.entity.Student;
import student.managementsystem.entity.Subject;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Real persistence test: runs against H2 with the Flyway-managed schema and
 * exercises the actual JPA mappings (identity generation, the many-to-many
 * student_subject xref, and both sides of the relationship).
 */
@DataJpaTest
class StudentRepositoryIntegrationTest {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void assigningSubject_persistsXref_andIsVisibleFromBothSides() {
        Student student = new Student("Alice", "alice@example.com", 20);
        Subject subject = new Subject("Mathematics", "MATH101");
        student.addSubject(subject); // cascades PERSIST to the subject

        studentRepository.save(student);
        // Flush to the DB and detach everything so the next reads hit the database,
        // proving the xref row was actually written and the mapping reloads it.
        entityManager.flush();
        entityManager.clear();

        Student reloaded = studentRepository.findById(student.getId()).orElseThrow();
        assertThat(reloaded.getId()).isNotNull();
        assertThat(reloaded.getSubjects())
                .extracting(Subject::getName)
                .containsExactly("Mathematics");

        // Inverse side (mappedBy) must also reflect the relationship.
        Subject reloadedSubject = subjectRepository.findById(subject.getId()).orElseThrow();
        assertThat(reloadedSubject.getStudents())
                .extracting(Student::getEmail)
                .containsExactly("alice@example.com");
    }

    @Test
    void existsByEmail_reflectsPersistedState() {
        studentRepository.save(new Student("Bob", "bob@example.com", 21));
        entityManager.flush();

        assertThat(studentRepository.existsByEmail("bob@example.com")).isTrue();
        assertThat(studentRepository.existsByEmail("missing@example.com")).isFalse();
    }
}
