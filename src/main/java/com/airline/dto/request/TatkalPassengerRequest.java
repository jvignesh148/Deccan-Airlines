package com.airline.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class TatkalPassengerRequest {
    @NotBlank @Size(max = 100) private String firstName;
    @NotBlank @Size(max = 100) private String lastName;
    private Integer age;
    private String gender;
}
