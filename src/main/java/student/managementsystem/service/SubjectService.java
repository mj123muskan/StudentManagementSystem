package student.managementsystem.service;

import student.managementsystem.dto.SubjectRequest;
import student.managementsystem.dto.SubjectResponse;

public interface SubjectService {

    SubjectResponse addSubject(SubjectRequest request);

    void deleteSubject(Long subjectId);
}
