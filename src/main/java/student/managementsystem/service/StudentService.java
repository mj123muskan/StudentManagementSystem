package student.managementsystem.service;

import student.managementsystem.dto.StudentRequest;
import student.managementsystem.dto.StudentResponse;

import java.util.List;

public interface StudentService {

    StudentResponse addStudent(StudentRequest request);

    StudentResponse updateStudent(Long studentId, StudentRequest request);

    StudentResponse assignSubject(Long studentId, Long subjectId);

    List<StudentResponse> getAllStudentsWithSubjects();
}
