package com.kaggle.capstone.agents;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import org.springframework.stereotype.Component;

/**
 * TopicSeeker - Generates topics for a course
 */
@Component
public class TopicSeeker {
    public static BaseAgent create() {
        return LlmAgent.builder()
                .name("TopicSeeker")
                .description("Generates a list of topics for a course")
                .instruction("Generate a comprehensive list of topics for the requested course. Save them to 'raw_topics'.")
                .model("gemini-2.0-flash")
                .build();
    }
}
