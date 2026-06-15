package student.managementsystem.dto;

import student.managementsystem.entity.Student;

import java.util.List;
import java.util.stream.Collectors;

public class StudentResponse {

    private Long id;
    private String name;
    private String email;
    private Integer age;
    private List<SubjectResponse> subjects;

    public StudentResponse() {
    }

    public StudentResponse(Long id, String name, String email, Integer age, List<SubjectResponse> subjects) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.age = age;
        this.subjects = subjects;
    }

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public List<SubjectResponse> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<SubjectResponse> subjects) {
        this.subjects = subjects;
    }
}
