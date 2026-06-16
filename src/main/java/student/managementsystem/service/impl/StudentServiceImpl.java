package student.managementsystem.service.impl;

import student.managementsystem.dto.StudentRequest;
import student.managementsystem.dto.StudentResponse;
import student.managementsystem.entity.Student;
import student.managementsystem.entity.Subject;
import student.managementsystem.exception.DuplicateResourceException;
import student.managementsystem.exception.ResourceNotFoundException;
import student.managementsystem.repository.StudentRepository;
import student.managementsystem.repository.SubjectRepository;
import student.managementsystem.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;

    public StudentServiceImpl(StudentRepository studentRepository, SubjectRepository subjectRepository) {
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
    }

    @Override
    @Transactional
    public StudentResponse addStudent(StudentRequest request) {
        if (studentRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Student already exists with email: " + request.email());
        }
        Student student = new Student(request.name(), request.email(), request.age());
        return StudentResponse.from(studentRepository.save(student));
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long studentId, StudentRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        if (!student.getEmail().equals(request.email())
                && studentRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Student already exists with email: " + request.email());
        }

        student.setName(request.name());
        student.setEmail(request.email());
        student.setAge(request.age());
        return StudentResponse.from(studentRepository.save(student));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        return StudentResponse.from(student);
    }

    @Override
    @Transactional
    public StudentResponse assignSubject(Long studentId, Long subjectId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + subjectId));

        student.addSubject(subject);
        return StudentResponse.from(studentRepository.save(student));
    }

    @Override
    @Transactional
    public StudentResponse unassignSubject(Long studentId, Long subjectId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + subjectId));

        student.removeSubject(subject);
        return StudentResponse.from(studentRepository.save(student));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentResponse> getAllStudentsWithSubjects(Pageable pageable) {
        // Map to DTO inside the transaction so the lazy (batched) subjects load
        // here, not during JSON serialization (which would be outside the session).
        return studentRepository.findAll(pageable).map(StudentResponse::from);
    }
}
