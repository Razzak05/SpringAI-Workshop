
package com.razzak.java_ai_workshop.rag.advancedrag.compression;

import com.razzak.java_ai_workshop.rag.advancedrag.hybrid.HybridDocumentRetriever;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CompressionRagConfig {

    @Bean
    public ChatClient compressionChatClient(
            ChatClient.Builder builder) {

        return builder.build();
    }

    @Bean
    public RetrievalAugmentationAdvisor compressionRagAdvisor(
            HybridDocumentRetriever hybridDocumentRetriever,
            ContextualCompressionDocumentProcessor compressionProcessor) {

        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(hybridDocumentRetriever)
                .documentPostProcessors(compressionProcessor)
                .build();
    }

    @Bean
    public ChatClient compressionRagChatClient(
            ChatClient.Builder builder,
            @Qualifier("compressionRagAdvisor")
            RetrievalAugmentationAdvisor advisor) {

        return builder
                .defaultAdvisors(advisor)
                .build();
    }
}
