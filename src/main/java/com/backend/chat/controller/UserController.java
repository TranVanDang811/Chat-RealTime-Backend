package com.backend.chat.controller;


import com.backend.chat.dto.CreateUserRequest;
import com.backend.chat.dto.UserResponse;
import com.backend.chat.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public UserResponse createUser(@RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable String id) {
        return userService.getById(id);
    }

    @GetMapping
    public List<UserResponse> getAll() {
        return userService.getAll();
    }

//    @PutMapping("/{id}")
//    public UserResponse updateUser(@PathVariable String id,
//                                   @RequestBody UpdateUserRequest request) {
//        return userService.updateUser(id, request);
//    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
    }
}