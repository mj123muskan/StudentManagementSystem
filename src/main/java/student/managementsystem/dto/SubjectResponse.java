package student.managementsystem.dto;

import student.managementsystem.entity.Subject;

public record SubjectResponse(Long id, String name, String code) {

    public static SubjectResponse from(Subject subject) {
        return new SubjectResponse(subject.getId(), subject.getName(), subject.getCode());
    }
}
