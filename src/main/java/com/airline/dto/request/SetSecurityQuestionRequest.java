package com.airline.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class SetSecurityQuestionRequest {
    @NotNull private Long questionId;
    @NotBlank @Size(min = 2, max = 200) private String answer;
}
