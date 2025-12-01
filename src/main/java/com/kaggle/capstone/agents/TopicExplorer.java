package com.kaggle.capstone.agents;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LoopAgent;
import org.springframework.stereotype.Component;

/**
 * TopicExplorerAgent - Uses LoopAgent to iterate between TopicSeeker and TopicEvaluator
 * Loops until TopicEvaluator calls exitTopicLoop tool (when score > 90)
 */
@Component
public class TopicExplorer {
    public static BaseAgent create() {
        return LoopAgent.builder()
                .name("TopicExplorerAgent")
                .description("Explores and validates topics until high quality")
                .subAgents(TopicSeeker.create(), TopicEvaluator.create())
                .build();
    }
}
