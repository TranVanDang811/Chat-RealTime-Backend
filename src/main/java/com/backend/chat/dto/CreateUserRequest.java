package com.backend.chat.dto;

import lombok.Data;

@Data
public class CreateUserRequest {

    private String username;
    private String email;
    private String phoneNumber;
    private String password;
}
