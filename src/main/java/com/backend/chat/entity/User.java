package com.backend.chat.entity;



import com.backend.chat.common.enums.Gender;
import com.backend.chat.common.enums.UserStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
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
    String id;

    @Indexed(unique = true)
    String username;

    @Indexed(unique = true, sparse = true)
    String email;

    String fullName;

    @Indexed(unique = true, sparse = true)
    String phoneNumber;

    Gender gender;

    LocalDate dateOfBirth;

    String password;

    Set<String> roles;

    String avatar;

    UserStatus status; // ONLINE, OFFLINE

    Boolean isVerified;

    Boolean isActive;

    LocalDateTime lastSeen;

    LocalDateTime createdAt;

    LocalDateTime updatedAt;
}