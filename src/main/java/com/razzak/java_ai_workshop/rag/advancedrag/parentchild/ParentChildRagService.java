package com.razzak.java_ai_workshop.rag.advancedrag.parentchild;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class ParentChildRagService {

    private final ChatClient chatClient;
    private final RetrievalAugmentationAdvisor parentChildRagAdvisor;

    public ParentChildRagService(
            ChatClient.Builder chatClientBuilder,
            @Qualifier("parentChildRagAdvisor")
            RetrievalAugmentationAdvisor parentChildRagAdvisor) {

        this.chatClient = chatClientBuilder.build();
        this.parentChildRagAdvisor = parentChildRagAdvisor;
    }

    public String askQuestion(String question) {

        return chatClient.prompt()
                .advisors(parentChildRagAdvisor)
                .user(question)
                .call()
                .content();
    }
}