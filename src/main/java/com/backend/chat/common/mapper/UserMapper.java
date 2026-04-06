package com.backend.chat.common.mapper;

import com.backend.chat.dto.UserResponse;
import com.backend.chat.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);

    List<UserResponse> toResponses(List<User> users);
}
