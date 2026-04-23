package com.airline.dto.response;

import lombok.*;
@Data
@Builder
public class SecurityQuestionResponse {
    private Long questionId;
    private String questionText;
}
