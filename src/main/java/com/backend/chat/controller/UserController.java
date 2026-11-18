package com.backend.chat.controller;


import com.backend.chat.dto.ApiResponse;
import com.backend.chat.dto.UpdateProfileRequest;
import com.backend.chat.dto.UserResponse;
import com.backend.chat.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/myInfo")
    public ApiResponse<UserResponse> getMyInfo() {
        return ApiResponse.<UserResponse>builder()
                .result(userService.getMyInfo())
                .build();
    }

    @PostMapping("/avatar")
    public ApiResponse<UserResponse> uploadAvatar(
            @RequestParam("file") MultipartFile file
    ) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.uploadAvatar(file))
                .build();
    }

    @GetMapping({"/id/{id}", "/{id}"})
    public ApiResponse<UserResponse> getById(@PathVariable String id) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.getUserById(id))
                .build();
    }

    @GetMapping
    public ApiResponse<List<UserResponse>> getAll() {
        return ApiResponse.<List<UserResponse>>builder()
                .result(userService.getAll())
                .build();
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return ApiResponse.<Void>builder().build();
    }

    @GetMapping("/phone/{phone}")
    public ApiResponse<UserResponse> findByPhone(@PathVariable String phone) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.findByPhone(phone))
                .build();
    }

    @PutMapping("/profile")
    public ApiResponse<UserResponse> updateProfile(
            @RequestBody UpdateProfileRequest request
    ) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.updateProfile(request))
                .build();
    }
}