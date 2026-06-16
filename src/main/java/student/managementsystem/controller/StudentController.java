package student.managementsystem.controller;

import student.managementsystem.dto.StudentRequest;
import student.managementsystem.dto.StudentResponse;
import student.managementsystem.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "Manage students and their subject assignments")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @Operation(summary = "Add a new student")
    @PostMapping
    public ResponseEntity<StudentResponse> addStudent(@Valid @RequestBody StudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.addStudent(request));
    }

    @Operation(summary = "Update an existing student")
    @PutMapping("/{studentId}")
    public ResponseEntity<StudentResponse> updateStudent(@PathVariable Long studentId,
                                                         @Valid @RequestBody StudentRequest request) {
        return ResponseEntity.ok(studentService.updateStudent(studentId, request));
    }

    @Operation(summary = "Get a single student with their subjects")
    @GetMapping("/{studentId}")
    public ResponseEntity<StudentResponse> getStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(studentService.getStudent(studentId));
    }

    @Operation(summary = "Assign a subject to a student (writes the student_subject xref)")
    @PostMapping("/{studentId}/subjects/{subjectId}")
    public ResponseEntity<StudentResponse> assignSubject(@PathVariable Long studentId,
                                                         @PathVariable Long subjectId) {
        return ResponseEntity.ok(studentService.assignSubject(studentId, subjectId));
    }

    @Operation(summary = "Unassign a subject from a student (removes the xref row)")
    @DeleteMapping("/{studentId}/subjects/{subjectId}")
    public ResponseEntity<StudentResponse> unassignSubject(@PathVariable Long studentId,
                                                           @PathVariable Long subjectId) {
        return ResponseEntity.ok(studentService.unassignSubject(studentId, subjectId));
    }

    @Operation(summary = "List students with their subjects (paginated)")
    @GetMapping
    public ResponseEntity<PagedModel<StudentResponse>> getAllStudents(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(new PagedModel<>(studentService.getAllStudentsWithSubjects(pageable)));
    }
}
