
package com.razzak.java_ai_workshop.rag.advancedrag.Reranking;

import com.razzak.java_ai_workshop.rag.advancedrag.hybrid.HybridDocumentRetriever;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RerankingRagConfig {

    @Bean
    public RetrievalAugmentationAdvisor rerankingRagAdvisor(
            HybridDocumentRetriever hybridDocumentRetriever,
            CrossEncoderDocumentReranker crossEncoderDocumentReranker) {

        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(hybridDocumentRetriever)
                .documentPostProcessors(crossEncoderDocumentReranker)
                .build();
    }

    @Bean
    public ChatClient rerankingRagChatClient(
            ChatClient.Builder builder,
            @Qualifier("rerankingRagAdvisor")
            RetrievalAugmentationAdvisor advisor) {

        return builder
                .defaultAdvisors(advisor)
                .build();
    }
}
