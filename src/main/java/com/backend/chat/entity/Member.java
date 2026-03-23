package com.backend.chat.entity;

import com.backend.chat.common.enums.MemberRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "members")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Member {

    @Id
    private String id;

    private String roomId;

    private String userId;

    private MemberRole role; // ADMIN, MEMBER

    private LocalDateTime joinedAt;

    private Boolean isMuted;
}