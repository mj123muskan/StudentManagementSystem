package student.managementsystem.controller;

import student.managementsystem.dto.StudentRequest;
import student.managementsystem.dto.StudentResponse;
import student.managementsystem.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    /** add a new student. */
    @PostMapping
    public ResponseEntity<StudentResponse> addStudent(@Valid @RequestBody StudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.addStudent(request));
    }

    /** update an existing student. */
    @PutMapping("/{studentId}")
    public ResponseEntity<StudentResponse> updateStudent(@PathVariable Long studentId,
                                                         @Valid @RequestBody StudentRequest request) {
        return ResponseEntity.ok(studentService.updateStudent(studentId, request));
    }

    /** assign a subject to a student  */
    @PostMapping("/{studentId}/subjects/{subjectId}")
    public ResponseEntity<StudentResponse> assignSubject(@PathVariable Long studentId,
                                                         @PathVariable Long subjectId) {
        return ResponseEntity.ok(studentService.assignSubject(studentId, subjectId));
    }

    /** fetch the list of student details along with their subjects. */
    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudentsWithSubjects());
    }
}
