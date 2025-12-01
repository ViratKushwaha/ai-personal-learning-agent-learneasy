package com.kaggle.capstone.controller;

import com.kaggle.capstone.service.CourseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @PostMapping("")
    public ResponseEntity<?> generateCourse(@RequestBody Map<String, String> payload) {
        String userId = payload.get("userId");
        String topic = payload.get("user-query");

        String sessionId = courseService.generateCourse(userId, topic);
        
        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId, 
                "status", "started",
                "message", "Course generation started for topic: " + topic
        ));
    }
}
