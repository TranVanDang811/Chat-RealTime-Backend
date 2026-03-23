package com.backend.chat.auth.repository;

import com.backend.chat.auth.entity.InvalidatedToken;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface InvalidatedTokenRepository extends MongoRepository<InvalidatedToken, String> {

    boolean existsById(String id);

    long deleteAllByExpiryTimeBefore(Date now);
}
