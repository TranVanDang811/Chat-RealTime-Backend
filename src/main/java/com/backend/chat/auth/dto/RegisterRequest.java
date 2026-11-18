package com.backend.chat.auth.dto;

import com.backend.chat.common.enums.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RegisterRequest {
    @NotBlank(message = "Username cannot be blank")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    @NotBlank(message = "Password cannot be blank")
    @Size(min = 4, message = "Password must be at least 4 characters")
    private String password;

    private String phoneNumber;
    private LocalDate dateOfBirth;

    @NotBlank(message = "Full name cannot be blank")
    private String fullName;

    private Gender gender;

    @Email(message = "Email format is invalid")
    private String email;
}