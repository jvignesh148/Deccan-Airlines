package com.airline.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ResetPasswordWithAnswerRequest {
    @NotBlank @Email private String email;
    @NotNull private Long questionId;
    @NotBlank private String answer;
    @NotBlank @Size(min = 8, max = 64)
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&]).*$")
    private String newPassword;
}
