package com.kaggle.capstone.service;

import com.google.adk.agents.BaseAgent;
import com.google.adk.artifacts.InMemoryArtifactService;
import com.google.adk.runner.InMemoryRunner;
import com.google.adk.runner.Runner;
import com.google.adk.sessions.InMemorySessionService;
import com.google.adk.sessions.Session;
import com.kaggle.capstone.agents.TopicContentExplorer;
import com.kaggle.capstone.agents.TopicExplorer;
import com.kaggle.capstone.agents.TopicFinder;
import com.kaggle.capstone.model.Course;
import com.kaggle.capstone.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CourseService {

    private final InMemorySessionService sessionService;
    private final CourseRepository courseRepository;

    public CourseService(InMemorySessionService sessionService, CourseRepository courseRepository) {
        this.sessionService = sessionService;
        this.courseRepository = courseRepository;
    }

    public String generateCourse(String userId, String query) {
        String sessionId = UUID.randomUUID().toString();
        String appName = "learning-agent";

        // 1. Create Session
        Session session = sessionService.createSession(appName, userId, new ConcurrentHashMap<>(), sessionId).blockingGet();
        session.state().put("user_query", query);

        // 2. Create Course Entity (Draft)
        Course course = new Course();
        course.setUserId(userId);
        course.setTitle(query); // Temporary title
        course.setDescription("Course on " + query);
        course.setStatus("GENERATING");
        courseRepository.save(course);

        // 3. Run Topic Explorer Agent asynchronously
            try {

                BaseAgent topicFinder = TopicFinder.create();
                InMemoryRunner topicFinderRunner = new InMemoryRunner(topicFinder);
                topicFinderRunner.runAsync(topicFinderRunner.appName(), userId,  )
//                BaseAgent topicExplorerAgent = TopicExplorer.create();
//                Runner topicRunner = new Runner(topicExplorerAgent, appName, new InMemoryArtifactService(), sessionService);
//
//                String prompt = "Generate and evaluate a list of high-quality topics for a course on: " + query;
//                topicRunner.run(sessionId, prompt, null);
//
//                System.out.println("Topic exploration completed");
//
//                // 4. Run Content Explorer Agent
//                BaseAgent contentExplorerAgent = TopicContentExplorer.create();
//                Runner contentRunner = new Runner(contentExplorerAgent, appName, new InMemoryArtifactService(), sessionService);
//
//                String contentPrompt = "Create comprehensive learning content for all topics.";
//                contentRunner.run(sessionId, contentPrompt, null);
//
//                System.out.println("Content exploration completed");
//
//                // 5. Update Course Status
//                course.setStatus("COMPLETED");
//                course.setDescription("Generated course on " + query + " with AI");
//                courseRepository.save(course);
                
            } catch (Exception e) {
                System.err.println("Error generating course: " + e.getMessage());
                e.printStackTrace();
                course.setStatus("FAILED");
                courseRepository.save(course);
            }
        return sessionId;
    }
}
