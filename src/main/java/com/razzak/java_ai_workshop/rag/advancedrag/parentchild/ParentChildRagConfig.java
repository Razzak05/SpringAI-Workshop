package com.razzak.java_ai_workshop.rag.advancedrag.parentchild;

import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ParentChildRagConfig {

    @Bean
    public RetrievalAugmentationAdvisor parentChildRagAdvisor(
            ParentChildDocumentRetriever documentRetriever) {

        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(documentRetriever)
                .build();
    }
}