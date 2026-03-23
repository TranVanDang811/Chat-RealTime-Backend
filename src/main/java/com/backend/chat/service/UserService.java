package com.backend.chat.service;

import com.backend.chat.dto.CreateUserRequest;
import com.backend.chat.dto.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse createUser(CreateUserRequest request);

    UserResponse getById(String id);

    List<UserResponse> getAll();

//    UserResponse updateUser(String id, UpdateUserRequest request);

    void deleteUser(String id);
}