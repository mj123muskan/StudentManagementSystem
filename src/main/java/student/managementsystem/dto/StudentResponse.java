package student.managementsystem.dto;

import student.managementsystem.entity.Student;

import java.util.List;
import java.util.stream.Collectors;

public record StudentResponse(Long id, String name, String email, Integer age, List<SubjectResponse> subjects) {

    public static StudentResponse from(Student student) {
        List<SubjectResponse> subjectResponses = student.getSubjects().stream()
                .map(SubjectResponse::from)
                .collect(Collectors.toList());
        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getAge(),
                subjectResponses
        );
    }
}
