package com.backend.chat.repository;

import com.backend.chat.entity.Member;
import org.springframework.data.mongodb.repository.MongoRepository;


public interface MemberRepository extends MongoRepository<Member, String> {

}