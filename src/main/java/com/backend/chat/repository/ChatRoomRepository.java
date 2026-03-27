package com.backend.chat.repository;

import com.backend.chat.entity.ChatRoom;
import com.backend.chat.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatRoomRepository extends MongoRepository<ChatRoom, String> {

    ChatRoom findByRoomId(String roomId);

    List<ChatRoom> findByMemberIdsContaining(String userId);
}