package com.backend.chat.service.impl;


import com.backend.chat.common.exception.AppException;
import com.backend.chat.common.exception.ErrorCode;
import com.backend.chat.common.mapper.UserMapper;
import com.backend.chat.dto.UpdateProfileRequest;
import com.backend.chat.dto.UserResponse;
import com.backend.chat.entity.User;
import com.backend.chat.repository.UserRepository;
import com.backend.chat.service.CloudinaryService;
import com.backend.chat.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final CloudinaryService cloudinaryService;
    private final UserMapper userMapper;

    @Override
    public UserResponse findByPhone(String phone) {
        User user = userRepository.findByPhoneNumber(phone)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        return userMapper.toResponse(user);
    }

    @Override
    @PostAuthorize("hasRole('ADMIN') or returnObject.id == authentication.name")
    public UserResponse getUserById(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        return userMapper.toResponse(user);
    }

    @Override
    public UserResponse getMyInfo() {
        String userId = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName(); // = sub

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        return userMapper.toResponse(user);
    }

    @Override
    public List<UserResponse> getAll() {
        return userMapper.toResponses(userRepository.findAll());
    }


    @Override
    public void deleteUser(String id) {
        userRepository.deleteById(id);
    }

    @Override
    public UserResponse uploadAvatar(MultipartFile file) {
        String userId = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String imageUrl = cloudinaryService.uploadFile(file);

        user.setAvatar(imageUrl);
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);

        return userMapper.toResponse(user);
    }
    @Override
    public UserResponse updateProfile(UpdateProfileRequest request) {
        String userId = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        // update field
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setGender(request.getGender());
        user.setDateOfBirth(request.getDateOfBirth());
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);

        return userMapper.toResponse(user);
    }
}

