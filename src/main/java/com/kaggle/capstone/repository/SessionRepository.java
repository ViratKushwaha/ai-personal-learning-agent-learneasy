package com.kaggle.capstone.repository;

import com.kaggle.capstone.model.SessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<SessionEntity, String> {
    Optional<SessionEntity> findBySessionIdAndUserId(String sessionId, String userId);
}
