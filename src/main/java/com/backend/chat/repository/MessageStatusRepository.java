package com.backend.chat.repository;


import com.backend.chat.entity.MessageStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageStatusRepository extends MongoRepository<MessageStatus, String> {

    Optional<MessageStatus> findByMessageIdAndUserId(String messageId, String userId);

    List<MessageStatus> findByUserIdAndIsSeenFalse(String userId);
    List<MessageStatus> findByMessageIdInAndUserId(List<String> messageIds, String userId);
}