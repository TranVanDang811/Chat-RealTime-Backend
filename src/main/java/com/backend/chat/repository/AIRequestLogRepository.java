package com.backend.chat.repository;


import com.backend.chat.entity.AIRequestLog;
import org.springframework.data.mongodb.repository.MongoRepository;


public interface AIRequestLogRepository extends MongoRepository<AIRequestLog, String> {

}
