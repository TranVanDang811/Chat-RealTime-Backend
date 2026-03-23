package com.backend.chat.entity;


import com.backend.chat.common.enums.Role;
import com.backend.chat.common.enums.UserStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Set;

@Document(collection = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User {

    @Id
    private String id;

    private String username;

    private String email;

    private String password;

    Set<String> roles;

    private String avatar;

    private UserStatus status; // ONLINE, OFFLINE

    private Boolean isVerified;

    private Boolean isActive;

    private LocalDateTime lastSeen;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}