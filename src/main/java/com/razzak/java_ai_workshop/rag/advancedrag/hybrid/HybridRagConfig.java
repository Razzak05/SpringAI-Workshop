
package com.razzak.java_ai_workshop.rag.advancedrag.hybrid;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HybridRagConfig {

    @Bean
    public RetrievalAugmentationAdvisor hybridRagAdvisor(HybridDocumentRetriever hybridDocumentRetriever) {

        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(hybridDocumentRetriever)
                .build();
    }

    @Bean
    public ChatClient hybridRagChatClient(ChatClient.Builder builder, RetrievalAugmentationAdvisor hybridRagAdvisor) {

        return builder
                .defaultAdvisors(hybridRagAdvisor)
                .build();
    }
}
