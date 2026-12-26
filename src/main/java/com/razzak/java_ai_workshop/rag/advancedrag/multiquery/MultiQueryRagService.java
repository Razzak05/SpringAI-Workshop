package com.razzak.java_ai_workshop.rag.advancedrag.multiquery;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class MultiQueryRagService {

    private final ChatClient chatClient;
    private final RetrievalAugmentationAdvisor multiQueryRagAdvisor;

    public MultiQueryRagService(
            ChatClient.Builder chatClientBuilder,
            @Qualifier("multiQueryRagAdvisor")
            RetrievalAugmentationAdvisor multiQueryRagAdvisor) {

        this.chatClient = chatClientBuilder.build();
        this.multiQueryRagAdvisor = multiQueryRagAdvisor;
    }

    public String askQuestion(String question) {

        return chatClient.prompt()
                .advisors(multiQueryRagAdvisor)
                .user(question)
                .call()
                .content();
    }
}