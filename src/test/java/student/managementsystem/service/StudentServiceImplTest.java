package student.managementsystem.service;

import student.managementsystem.dto.StudentRequest;
import student.managementsystem.dto.StudentResponse;
import student.managementsystem.entity.Student;
import student.managementsystem.entity.Subject;
import student.managementsystem.exception.DuplicateResourceException;
import student.managementsystem.exception.ResourceNotFoundException;
import student.managementsystem.repository.StudentRepository;
import student.managementsystem.repository.SubjectRepository;
import student.managementsystem.service.impl.StudentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @InjectMocks
    private StudentServiceImpl studentService;

    @Test
    void addStudent_savesAndReturnsResponse() {
        StudentRequest request = new StudentRequest("Alice", "alice@example.com", 20);
        when(studentRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student s = invocation.getArgument(0);
            s.setId(1L);
            return s;
        });

        StudentResponse response = studentService.addStudent(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Alice");
        assertThat(response.email()).isEqualTo("alice@example.com");
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void addStudent_duplicateEmail_throws() {
        StudentRequest request = new StudentRequest("Alice", "alice@example.com", 20);
        when(studentRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> studentService.addStudent(request))
                .isInstanceOf(DuplicateResourceException.class);
        verify(studentRepository, never()).save(any());
    }

    @Test
    void updateStudent_updatesFields() {
        Student existing = new Student("Old", "old@example.com", 19);
        existing.setId(5L);
        when(studentRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(studentRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));

        StudentResponse response =
                studentService.updateStudent(5L, new StudentRequest("New", "new@example.com", 21));

        assertThat(response.name()).isEqualTo("New");
        assertThat(response.email()).isEqualTo("new@example.com");
        assertThat(response.age()).isEqualTo(21);
    }

    @Test
    void updateStudent_notFound_throws() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                studentService.updateStudent(99L, new StudentRequest("X", "x@example.com", 20)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getStudent_returnsResponse() {
        Student student = new Student("Alice", "alice@example.com", 20);
        student.setId(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        StudentResponse response = studentService.getStudent(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Alice");
    }

    @Test
    void getStudent_notFound_throws() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudent(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void assignSubject_addsSubjectToStudent() {
        Student student = new Student("Alice", "alice@example.com", 20);
        student.setId(1L);
        Subject subject = new Subject("Math", "MATH101");
        subject.setId(2L);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(subjectRepository.findById(2L)).thenReturn(Optional.of(subject));
        when(studentRepository.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));

        StudentResponse response = studentService.assignSubject(1L, 2L);

        assertThat(response.subjects()).hasSize(1);
        assertThat(response.subjects().get(0).name()).isEqualTo("Math");
    }

    @Test
    void assignSubject_subjectNotFound_throws() {
        Student student = new Student("Alice", "alice@example.com", 20);
        student.setId(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(subjectRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.assignSubject(1L, 2L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void unassignSubject_removesSubjectFromStudent() {
        Student student = new Student("Alice", "alice@example.com", 20);
        student.setId(1L);
        Subject subject = new Subject("Math", "MATH101");
        subject.setId(2L);
        student.addSubject(subject);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(subjectRepository.findById(2L)).thenReturn(Optional.of(subject));
        when(studentRepository.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));

        StudentResponse response = studentService.unassignSubject(1L, 2L);

        assertThat(response.subjects()).isEmpty();
    }

    @Test
    void getAllStudentsWithSubjects_mapsSubjects() {
        Student student = new Student("Alice", "alice@example.com", 20);
        student.setId(1L);
        student.getSubjects().add(new Subject("Math", "MATH101"));
        Pageable pageable = PageRequest.of(0, 20);
        when(studentRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(student)));

        Page<StudentResponse> result = studentService.getAllStudentsWithSubjects(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).subjects()).hasSize(1);
    }
}
