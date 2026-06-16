package student.managementsystem.dto;

import jakarta.validation.constraints.NotBlank;

public record SubjectRequest(

        @NotBlank(message = "name is required")
        String name,

        @NotBlank(message = "code is required")
        String code
) {
}
