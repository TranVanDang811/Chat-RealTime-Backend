package com.backend.chat.entity;

import com.backend.chat.common.enums.FriendStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "friendships")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@CompoundIndex(name = "friendship_sender_receiver_idx", def = "{'senderId': 1, 'receiverId': 1}")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Friendship {

    @Id
    String id;

    String senderId;
    String receiverId;

    FriendStatus status;

    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}