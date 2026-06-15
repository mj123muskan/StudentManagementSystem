package student.managementsystem.service;

import student.managementsystem.dto.SubjectRequest;
import student.managementsystem.dto.SubjectResponse;
import student.managementsystem.entity.Student;
import student.managementsystem.entity.Subject;
import student.managementsystem.exception.DuplicateResourceException;
import student.managementsystem.exception.ResourceNotFoundException;
import student.managementsystem.exception.SubjectInUseException;
import student.managementsystem.repository.SubjectRepository;
import student.managementsystem.service.impl.SubjectServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubjectServiceImplTest {

    @Mock
    private SubjectRepository subjectRepository;

    @InjectMocks
    private SubjectServiceImpl subjectService;

    @Test
    void addSubject_savesAndReturnsResponse() {
        SubjectRequest request = new SubjectRequest("Math", "MATH101");
        when(subjectRepository.existsByName("Math")).thenReturn(false);
        when(subjectRepository.save(any(Subject.class))).thenAnswer(invocation -> {
            Subject s = invocation.getArgument(0);
            s.setId(10L);
            return s;
        });

        SubjectResponse response = subjectService.addSubject(request);

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getName()).isEqualTo("Math");
        assertThat(response.getCode()).isEqualTo("MATH101");
    }

    @Test
    void addSubject_duplicateName_throws() {
        when(subjectRepository.existsByName("Math")).thenReturn(true);

        assertThatThrownBy(() -> subjectService.addSubject(new SubjectRequest("Math", "MATH101")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(subjectRepository, never()).save(any());
    }

    @Test
    void deleteSubject_notAssigned_deletes() {
        Subject subject = new Subject("Math", "MATH101");
        subject.setId(10L);
        when(subjectRepository.findById(10L)).thenReturn(Optional.of(subject));

        subjectService.deleteSubject(10L);

        verify(subjectRepository).delete(subject);
    }

    @Test
    void deleteSubject_assignedToStudent_throws() {
        Subject subject = new Subject("Math", "MATH101");
        subject.setId(10L);
        subject.getStudents().add(new Student("Alice", "alice@example.com", 20));
        when(subjectRepository.findById(10L)).thenReturn(Optional.of(subject));

        assertThatThrownBy(() -> subjectService.deleteSubject(10L))
                .isInstanceOf(SubjectInUseException.class);
        verify(subjectRepository, never()).delete(any());
    }

    @Test
    void deleteSubject_notFound_throws() {
        when(subjectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subjectService.deleteSubject(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
