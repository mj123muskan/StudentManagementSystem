package student.managementsystem.controller;

import student.managementsystem.dto.StudentRequest;
import student.managementsystem.dto.StudentResponse;
import student.managementsystem.dto.SubjectResponse;
import student.managementsystem.exception.ResourceNotFoundException;
import student.managementsystem.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StudentService studentService;

    @Test
    void addStudent_returns201() throws Exception {
        StudentRequest request = new StudentRequest("Alice", "alice@example.com", 20);
        when(studentService.addStudent(any()))
                .thenReturn(new StudentResponse(1L, "Alice", "alice@example.com", 20, List.of()));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alice"));
    }

    @Test
    void addStudent_dataIntegrityViolation_returns409() throws Exception {
        // Backstop for the check-then-insert race: DB unique constraint fires
        // after the existsByEmail pre-check -> should surface as 409, not 500.
        StudentRequest request = new StudentRequest("Alice", "alice@example.com", 20);
        when(studentService.addStudent(any()))
                .thenThrow(new DataIntegrityViolationException("duplicate key value violates unique constraint"));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void addStudent_invalidEmail_returns400() throws Exception {
        StudentRequest request = new StudentRequest("Alice", "not-an-email", 20);

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateStudent_returns200() throws Exception {
        StudentRequest request = new StudentRequest("New", "new@example.com", 21);
        when(studentService.updateStudent(eq(5L), any()))
                .thenReturn(new StudentResponse(5L, "New", "new@example.com", 21, List.of()));

        mockMvc.perform(put("/api/students/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New"));
    }

    @Test
    void assignSubject_returns200() throws Exception {
        StudentResponse response = new StudentResponse(1L, "Alice", "alice@example.com", 20,
                List.of(new SubjectResponse(2L, "Math", "MATH101")));
        when(studentService.assignSubject(1L, 2L)).thenReturn(response);

        mockMvc.perform(post("/api/students/1/subjects/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subjects[0].name").value("Math"));
    }

    @Test
    void assignSubject_studentNotFound_returns404() throws Exception {
        when(studentService.assignSubject(1L, 2L))
                .thenThrow(new ResourceNotFoundException("Student not found with id: 1"));

        mockMvc.perform(post("/api/students/1/subjects/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getStudent_returns200() throws Exception {
        when(studentService.getStudent(1L))
                .thenReturn(new StudentResponse(1L, "Alice", "alice@example.com", 20, List.of()));

        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alice"));
    }

    @Test
    void unassignSubject_returns200() throws Exception {
        when(studentService.unassignSubject(1L, 2L))
                .thenReturn(new StudentResponse(1L, "Alice", "alice@example.com", 20, List.of()));

        mockMvc.perform(delete("/api/students/1/subjects/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subjects").isEmpty());
    }

    @Test
    void getAllStudents_returnsPagedModel() throws Exception {
        Page<StudentResponse> page = new PageImpl<>(List.of(
                new StudentResponse(1L, "Alice", "alice@example.com", 20,
                        List.of(new SubjectResponse(2L, "Math", "MATH101")))));
        when(studentService.getAllStudentsWithSubjects(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Alice"))
                .andExpect(jsonPath("$.content[0].subjects[0].code").value("MATH101"));
    }
}
