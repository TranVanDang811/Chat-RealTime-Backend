package com.backend.chat.repository;

import com.backend.chat.common.enums.FriendStatus;
import com.backend.chat.entity.Friendship;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends MongoRepository<Friendship, String> {

    Optional<Friendship> findBySenderIdAndReceiverIdOrReceiverIdAndSenderId(
            String senderId, String receiverId,
            String receiverId2, String senderId2
    );

    List<Friendship> findByReceiverIdAndStatus(String receiverId, FriendStatus status);

    List<Friendship> findBySenderIdAndStatus(String senderId, FriendStatus status);

    @Query("""
{
  "$or": [
    { "senderId": ?0, "status": ?1 },
    { "receiverId": ?0, "status": ?1 }
  ]
}
""")
    List<Friendship> findFriends(String userId, FriendStatus status);
}
