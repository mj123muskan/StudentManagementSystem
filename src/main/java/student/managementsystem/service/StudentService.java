package student.managementsystem.service;

import student.managementsystem.dto.StudentRequest;
import student.managementsystem.dto.StudentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentService {

    StudentResponse addStudent(StudentRequest request);

    StudentResponse updateStudent(Long studentId, StudentRequest request);

    StudentResponse getStudent(Long studentId);

    StudentResponse assignSubject(Long studentId, Long subjectId);

    StudentResponse unassignSubject(Long studentId, Long subjectId);

    Page<StudentResponse> getAllStudentsWithSubjects(Pageable pageable);
}
