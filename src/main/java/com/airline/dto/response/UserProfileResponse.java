package com.airline.dto.response;

import com.airline.enums.Gender;
import com.airline.enums.Role;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Data
@Builder
public class UserProfileResponse {
    private Long userId; private String firstName; private String lastName;
    private String email; private String phone; private LocalDate dateOfBirth;
    private String passportNumber; private String nationality;
    private Gender gender; private Role role; private LocalDateTime createdAt;
}
