package com.kaggle.capstone.agents;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.agents.LoopAgent;
import org.springframework.stereotype.Component;

/**
 * ContentWorkerLoop - Creates content for a specific topic with evaluation loop
 * Loops until content_score > 95
 */
@Component  
public class TopicContentWorker {
    public static BaseAgent create(String topic) {
        // Worker that researches and creates content
        BaseAgent worker = LlmAgent.builder()
                .name("TopicContentExplorerWorker_" + topic.replaceAll("\\s+", "_"))
                .instruction("Research and write comprehensive, detailed content for the topic: '" + topic + "'. Use Google Search to find authoritative sources. Save your content to 'raw_content'.")
                .model("gemini-2.0-flash")
                // TODO: Add .tools(GoogleSearch.create(), CodeExecution.create()) when ADK tools are available
                .build();
        
        // Evaluator that scores the content and exits when quality is high
        BaseAgent evaluator = TopicContentEvaluator.create();
        
        // Loop until content is high quality (evaluator will call exitContentLoop)
        return LoopAgent.builder()
                .name("ContentWorkerLoop_" + topic.replaceAll("\\s+", "_"))
                .description("Creates and evaluates content for: " + topic)
                .subAgents(worker, evaluator)
                .build();
    }
}
