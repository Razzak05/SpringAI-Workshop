package com.razzak.java_ai_workshop.rag.advancedrag.multiquery;

import com.razzak.java_ai_workshop.rag.advancedrag.hybrid.HybridDocumentRetriever;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.ai.rag.preretrieval.query.expansion.QueryExpander;
import org.springframework.ai.rag.retrieval.join.ConcatenationDocumentJoiner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MultiQueryRagConfig {

    @Bean
    public RetrievalAugmentationAdvisor multiQueryRagAdvisor(
            ChatClient.Builder chatClientBuilder,
            HybridDocumentRetriever hybridDocumentRetriever) {

        QueryExpander queryExpander = MultiQueryExpander.builder()
                .chatClientBuilder(chatClientBuilder)
                .numberOfQueries(3)
                .includeOriginal(true)
                .build();

        return RetrievalAugmentationAdvisor.builder()
                .queryExpander(queryExpander)
                .documentRetriever(hybridDocumentRetriever)
                .documentJoiner(new ConcatenationDocumentJoiner())
                .build();
    }
}
