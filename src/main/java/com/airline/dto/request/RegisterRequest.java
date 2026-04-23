package com.airline.dto.request;

import com.airline.enums.Gender;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class RegisterRequest {
    @NotBlank @Size(max = 100) private String firstName;
    @NotBlank @Size(max = 100) private String lastName;
    @NotBlank @Email private String email;
    @NotBlank @Size(min = 8, max = 64)
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&]).*$",
            message = "Must contain uppercase, lowercase, digit, and special char")
    private String password;
    @Size(max = 20) private String phone;
    private LocalDate dateOfBirth;
    private String nationality;
    private Gender gender;
}