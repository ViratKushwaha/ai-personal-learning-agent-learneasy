package com.kaggle.capstone.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "agent_sessions")
@Data
@NoArgsConstructor
public class SessionEntity {
    @Id
    private String sessionId;

    @Column(nullable = false)
    private String userId;

    @Column(columnDefinition = "TEXT")
    private String stateJson;

    @Column(columnDefinition = "TEXT")
    private String historyJson;

    public SessionEntity(String sessionId, String userId) {
        this.sessionId = sessionId;
        this.userId = userId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getUserId() {
        return userId;
    }
}
