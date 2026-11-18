package com.backend.chat.dto;

import com.backend.chat.common.enums.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateProfileRequest {
    @NotBlank(message = "Full name cannot be blank")
    String fullName;

    @Email(message = "Email format is invalid")
    String email;

    Gender gender;
    LocalDate dateOfBirth;
}
