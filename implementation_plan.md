# Implementation Plan - AI Personal Learning Agent

## Goal Description
Build a **Multi-Agent System (MAS)** for personal learning using **Google ADK**.
*   **Tech Stack**: Spring Boot (Backend), Angular + Material (Frontend), Google ADK (Agents), Postgres (Data), Milvus (Vector DB).
*   **Infrastructure**: Kubernetes (K8s).

## User Review Required
> [!IMPORTANT]
> **Session**: We will use `DatabaseSessionService` which uses **Spring Data JPA** to persist sessions to Postgres.
> **Built-in Tools**: `google_search`, `built_in_code_execution`.
> **Agent Naming**: `Orchestrator Agent`, `TopicExplorerAgent`, `TopicContentExplorerAgent`.

## Proposed Architecture

### 1. Infrastructure (Kubernetes First)
*   **PostgreSQL**: K8s StatefulSet.
*   **Milvus**: K8s Deployment.
*   **Spring Boot App**: K8s Deployment.

### 2. Core Agent Workflow (Google ADK)

#### A. Concepts & State Management
*   **Persistent Session**: `DatabaseSessionService` (JPA).
*   **Context**: `InvocationContext`.

#### B. Agent Definitions (with Snippets)

**1. Session Management (Spring Data JPA)**
We will use a JPA Repository to handle the DB interactions.
```java
// SessionEntity.java (JPA Entity)
@Entity
@Table(name = "agent_sessions")
public class SessionEntity {
    @Id
    private String sessionId;
    private String userId;
    @Column(columnDefinition = "TEXT")
    private String stateJson;
    // ...
}

// SessionRepository.java
public interface SessionRepository extends JpaRepository<SessionEntity, String> {
}

// DatabaseSessionService.java
@Service
public class DatabaseSessionService implements SessionService {
    private final SessionRepository sessionRepository;

    public DatabaseSessionService(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @Override
    public Session createSession(String appName, ...) {
        SessionEntity entity = new SessionEntity(...);
        sessionRepository.save(entity);
        return mapToAdkSession(entity);
    }
    // ...
}
```

**2. TopicExplorerAgent (Loop Pattern with Escalation)**
```java
// TopicExplorerAgent.java
public class TopicExplorerAgent {
    public static BaseAgent create() {
        return LoopAgent.builder()
            .name("TopicExplorerAgent")
            .subAgents(TopicSeeker.create(), TopicEvaluator.create())
            // terminationCondition not supported in 0.4.0, using Tool Escalation instead
            .build();
    }
}

// TopicEvaluator.java
public class TopicEvaluator {
    public static BaseAgent create() {
        return LlmAgent.builder()
            .name("TopicEvaluator")
            .tools(FunctionTool.from(TopicEvaluator::exitTopicLoop, ...)) // Tool sets escalate=true
            .instruction("... If score > 90, call exitTopicLoop ...")
            .build();
    }
}
```

**3. TopicContentExplorerAgent (Fan-out + Loop)**
```java
// TopicContentExplorerAgent.java
public class TopicContentExplorerAgent {
    public static BaseAgent create() {
        return ParallelAgent.builder()
            .name("TopicContentExplorerAgent")
            .fanOut(ctx -> {
                List<String> topics = (List<String>) ctx.getState().get("user_topics"); // Changed from approved_topics
                return topics.stream().map(ContentWorkerLoop::create).collect(Collectors.toList());
            })
            .build();
    }
}

// ContentWorkerLoop
class ContentWorkerLoop {
    public static BaseAgent create(String topic) {
        return LoopAgent.builder()
            .subAgents(
                TopicContentWorker.create(topic), 
                TopicContentEvaluator.create()
            )
            // terminationCondition replaced by Tool Escalation in Evaluator
            .build();
    }
}
```

**4. TopicFinder (Structured Output)**
```java
// TopicFinder.java
public class TopicFinder {
    public static BaseAgent create() {
        Schema topicListSchema = Schema.builder()
            .type(Type.ARRAY)
            .items(Schema.builder().type(Type.STRING).build())
            .build();

        return LlmAgent.builder()
            .name("TopicFinder")
            .outputSchema(topicListSchema)
            .outputKey("user_topics")
            .build();
    }
}
```

**5. Built-in Tools Integration**
```java
// TopicContentWorker.java
public class TopicContentWorker {
    public static BaseAgent create(String topic) {
        return LlmAgent.builder()
            .name("TopicContentWorker")
            .instruction("Search for detailed content on: " + topic)
            // Tools to be added when API confirmed
            .build();
    }
}
```

### 3. Data Model
*   **Postgres**: `users`, `courses`, `course_topics`, `topic_content`, `agent_sessions`.
*   **Milvus**: `courses` collection.

## Proposed Changes

### Backend (Spring Boot)
#### [NEW] [pom.xml](file:///pom.xml)
*   `com.google.adk:google-adk:0.3.0`.
*   `io.milvus:milvus-sdk-java`.
*   `spring-boot-starter-data-jpa`.
*   `postgresql`.

#### [NEW] [Agent System]
*   `com.example.agent.adk.AgentFactory`.
*   `com.example.agent.service.DatabaseSessionService`.
*   `com.example.agent.repository.SessionRepository`.

### Frontend (Angular)
#### [NEW] [Angular Material]
*   Standard Material components.

## Verification Plan
1.  **JPA Persistence**: Verify `DatabaseSessionService` saves sessions to the `agent_sessions` table via `SessionRepository`.
2.  **Tool Usage**: Verify `TopicContentExplorerWorker` calls `google_search`.
