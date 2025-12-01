package com.kaggle.capstone.agents;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.genai.types.Schema;
import com.google.genai.types.Type;
import org.springframework.stereotype.Component;

/**
 * TopicFinder - Generates topics for a course as a structured JSON array
 */
@Component
public class TopicFinder {
    public static BaseAgent create() {
        Schema topicListSchema = Schema.builder()
                .type(Type.Known.ARRAY)
                .description("A list of relevant topics found based on the query.")
                .items(Schema.builder().type(Type.Known.STRING).build())
                .build();

        return LlmAgent.builder()
                .name("TopicFinder")
                .description("Based on user_query identify the topics")
                .instruction("""
                    Based on user_query identify the topics.
                    Return a JSON array of strings representing the topics.
                    {user_query}
                """)
                .model("gemini-2.0-flash")
                .outputSchema(topicListSchema)
                .outputKey("user_topics")
                .build();
    }
}
