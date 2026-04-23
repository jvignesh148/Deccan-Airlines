package com.airline.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class VerifySecurityAnswerRequest {
    @NotBlank
    @Email
    private String email;
    @NotNull
    private Long questionId;
    @NotBlank
    private String answer;
}
