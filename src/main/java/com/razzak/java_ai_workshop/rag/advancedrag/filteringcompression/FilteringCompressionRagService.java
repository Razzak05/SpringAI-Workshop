package com.razzak.java_ai_workshop.rag.advancedrag.filteringcompression;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.stereotype.Service;

@Service
public class FilteringCompressionRagService {

    private final ChatClient chatClient;
    private final RetrievalAugmentationAdvisor advisor;

    public FilteringCompressionRagService(
            ChatClient.Builder builder,
            RetrievalAugmentationAdvisor filteringCompressionRagAdvisor) {

        this.chatClient = builder.build();
        this.advisor = filteringCompressionRagAdvisor;
    }

    public String chat(String question) {

        return chatClient.prompt()
                .advisors(advisor)
                .user(question)
                .call()
                .content();
    }
}