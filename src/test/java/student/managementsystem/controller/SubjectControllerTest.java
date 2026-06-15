package student.managementsystem.controller;

import student.managementsystem.dto.SubjectRequest;
import student.managementsystem.dto.SubjectResponse;
import student.managementsystem.exception.SubjectInUseException;
import student.managementsystem.service.SubjectService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SubjectController.class)
class SubjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SubjectService subjectService;

    @Test
    void addSubject_returns201() throws Exception {
        SubjectRequest request = new SubjectRequest("Math", "MATH101");
        when(subjectService.addSubject(any()))
                .thenReturn(new SubjectResponse(10L, "Math", "MATH101"));

        mockMvc.perform(post("/api/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Math"));
    }

    @Test
    void addSubject_blankName_returns400() throws Exception {
        SubjectRequest request = new SubjectRequest("", "MATH101");

        mockMvc.perform(post("/api/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteSubject_returns204() throws Exception {
        doNothing().when(subjectService).deleteSubject(10L);

        mockMvc.perform(delete("/api/subjects/10"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteSubject_assignedToStudent_returns409() throws Exception {
        doThrow(new SubjectInUseException("Subject cannot be deleted because it is assigned to one or more students"))
                .when(subjectService).deleteSubject(10L);

        mockMvc.perform(delete("/api/subjects/10"))
                .andExpect(status().isConflict());
    }
}
