package com.kaggle.capstone.agents;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.Annotations;
import com.google.adk.tools.ToolContext;
import com.google.adk.tools.FunctionTool;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * TopicEvaluator - Evaluates the quality of topics and exits loop when quality is sufficient
 */
@Component
public class TopicEvaluator {
    
    public static Map<String, Object> exitLoop(@Annotations.Schema(name = "toolContext") ToolContext toolContext) {
        System.out.printf("[Tool Call] exitLoop triggered by %s \n", toolContext.agentName());
        toolContext.actions().setEscalate(true);
        //  Return empty dict as tools should typically return JSON-serializable output
        return Map.of();
    }
    
    public static BaseAgent create() {
        return LlmAgent.builder()
                .name("TopicEvaluator")
                .description("Evaluates the quality of topics")
                .instruction("Evaluate the 'raw_topics'. Give a score from 0-100 and save it to 'topic_score'. " +
                        "If the topic_score is greater than 90, call the 'exitTopicLoop' tool to signal completion. " +
                        "Otherwise, just save the score and provide feedback for improvement.")
                .model("gemini-2.0-flash")
                .tools(FunctionTool.create(TopicEvaluator.class, "exitTopicLoop"))
                .build();
    }
}
