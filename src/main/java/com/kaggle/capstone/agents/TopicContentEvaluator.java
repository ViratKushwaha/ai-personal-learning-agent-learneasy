package com.kaggle.capstone.agents;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.Annotations;
import com.google.adk.tools.ToolContext;
import com.google.adk.tools.FunctionTool;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * TopicContentEvaluator - Evaluates content quality and exits loop when sufficient
 */
@Component
public class TopicContentEvaluator {

    public static Map<String, Object> exitLoop(@Annotations.Schema(name = "toolContext") ToolContext toolContext) {
        System.out.printf("[Tool Call] exitLoop triggered by %s \n", toolContext.agentName());
        toolContext.actions().setEscalate(true);
        //  Return empty dict as tools should typically return JSON-serializable output
        return Map.of();
    }
    
    public static BaseAgent create() {
        return LlmAgent.builder()
                .name("TopicContentEvaluator")
                .description("Evaluates content quality")
                .instruction("Evaluate the 'raw_content' for completeness, accuracy, and depth. " +
                        "Score from 0-100 and save to 'content_score'. " +
                        "If content_score is greater than 95, call the 'exitContentLoop' tool to signal completion. " +
                        "Otherwise, provide specific feedback for improvement.")
                .model("gemini-2.0-flash")
                .tools(FunctionTool.create(TopicContentEvaluator.class, "exitContentLoop"))
                .build();
    }
}
