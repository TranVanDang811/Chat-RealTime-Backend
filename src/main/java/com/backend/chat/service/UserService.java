package com.backend.chat.service;


import com.backend.chat.dto.UpdateProfileRequest;
import com.backend.chat.dto.UserResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface UserService {


    List<UserResponse> getAll();

    UserResponse updateProfile(UpdateProfileRequest request);
    UserResponse getMyInfo();

    UserResponse getUserById(String userId);

    void deleteUser(String id);
    UserResponse findByPhone(String phone);
    UserResponse uploadAvatar(MultipartFile file);;
}