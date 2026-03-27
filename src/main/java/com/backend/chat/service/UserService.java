package com.backend.chat.service;

import com.backend.chat.dto.CreateUserRequest;
import com.backend.chat.dto.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse createUser(CreateUserRequest request);

    List<UserResponse> getAll();

//    UserResponse updateUser(String id, UpdateUserRequest request);
    UserResponse getMyInfo();

    UserResponse getUserById(String userId);

    void deleteUser(String id);
}