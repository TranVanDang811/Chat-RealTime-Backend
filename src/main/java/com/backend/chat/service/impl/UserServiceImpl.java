package com.backend.chat.service.impl;


import com.backend.chat.common.enums.Role;
import com.backend.chat.common.enums.UserStatus;
import com.backend.chat.dto.CreateUserRequest;
import com.backend.chat.dto.UserResponse;
import com.backend.chat.entity.User;
import com.backend.chat.repository.UserRepository;
import com.backend.chat.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserResponse createUser(CreateUserRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword()) // TODO: encode password
//                .role(Role.USER)
                .status(UserStatus.OFFLINE)
                .isActive(true)
                .isVerified(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return mapToResponse(userRepository.save(user));
    }

    @Override
    public UserResponse getById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return mapToResponse(user);
    }

    @Override
    public List<UserResponse> getAll() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

//    @Override
//    public UserResponse updateUser(String id, UpdateUserRequest request) {
//
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        if (request.getUsername() != null) {
//            user.setUsername(request.getUsername());
//        }
//
//        if (request.getAvatar() != null) {
//            user.setAvatar(request.getAvatar());
//        }
//
//        if (request.getIsActive() != null) {
//            user.setIsActive(request.getIsActive());
//        }
//
//        user.setUpdatedAt(LocalDateTime.now());
//
//        return mapToResponse(userRepository.save(user));
//    }

    @Override
    public void deleteUser(String id) {
        userRepository.deleteById(id);
    }

    // ================== MAPPER ==================
    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .avatar(user.getAvatar())
//                .role(user.getRole())
                .status(user.getStatus())
                .isActive(user.getIsActive())
                .isVerified(user.getIsVerified())
                .lastSeen(user.getLastSeen())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
