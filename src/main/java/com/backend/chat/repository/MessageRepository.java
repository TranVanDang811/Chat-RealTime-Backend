package com.backend.chat.repository;

import com.backend.chat.entity.Message;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends MongoRepository<Message, String> {

    List<Message> findByRoomIdOrderByCreatedAtDesc(
            String roomId,
            Pageable pageable
    );
}
