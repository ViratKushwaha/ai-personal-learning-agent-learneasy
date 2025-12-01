package com.kaggle.capstone.agents;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.agents.SequentialAgent;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * TopicContentExplorerAgent - Creates content for all approved topics sequentially
 * Note: ParallelAgent with fan-out will be implemented when parsing topics from state
 */
@Component
public class TopicContentExplorer {
    public static BaseAgent create() {
        // For now, create a sequential agent that will process topics
        // TODO: Implement ParallelAgent with fanOut to dynamically create ContentWorker loops
        return LlmAgent.builder()
                .name("TopicContentExplorerAgent")
                .description("Creates detailed content for approved topics")
                .instruction("Based on the approved topics, create comprehensive learning content for each topic.")
                .model("gemini-2.0-flash")
                .build();
    }
}
