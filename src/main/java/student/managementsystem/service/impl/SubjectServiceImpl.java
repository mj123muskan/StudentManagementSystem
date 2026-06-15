package student.managementsystem.service.impl;

import student.managementsystem.dto.SubjectRequest;
import student.managementsystem.dto.SubjectResponse;
import student.managementsystem.entity.Subject;
import student.managementsystem.exception.DuplicateResourceException;
import student.managementsystem.exception.ResourceNotFoundException;
import student.managementsystem.exception.SubjectInUseException;
import student.managementsystem.repository.SubjectRepository;
import student.managementsystem.service.SubjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;

    public SubjectServiceImpl(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    @Override
    @Transactional
    public SubjectResponse addSubject(SubjectRequest request) {
        if (subjectRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Subject already exists with name: " + request.getName());
        }
        Subject subject = new Subject(request.getName(), request.getCode());
        return SubjectResponse.from(subjectRepository.save(subject));
    }

    @Override
    @Transactional
    public void deleteSubject(Long subjectId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + subjectId));

        // Business rule: a subject assigned to one or more students cannot be deleted.
        if (!subject.getStudents().isEmpty()) {
            throw new SubjectInUseException(
                    "Subject cannot be deleted because it is assigned to one or more students");
        }

        subjectRepository.delete(subject);
    }
}
