package com.backend.chat.repository;

import com.backend.chat.entity.Member;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends MongoRepository<Member, String> {

    List<Member> findByRoomId(String roomId);

    Optional<Member> findByRoomIdAndUserId(String roomId, String userId);
}