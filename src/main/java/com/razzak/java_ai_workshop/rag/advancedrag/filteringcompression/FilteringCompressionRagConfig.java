package com.razzak.java_ai_workshop.rag.advancedrag.filteringcompression;

import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilteringCompressionRagConfig {

    @Bean
    public DocumentRetriever filteredDocumentRetriever(
            VectorStore vectorStore,
            @Value("${app.rag.filter.source}") String source) {

        FilterExpressionBuilder filterBuilder = new FilterExpressionBuilder();

        return VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .topK(5)
                .similarityThreshold(0.5)
                .filterExpression(
                        filterBuilder.eq("source", source).build()
                )
                .build();
    }

    @Bean
    public RetrievalAugmentationAdvisor filteringCompressionRagAdvisor(
            DocumentRetriever filteredDocumentRetriever,
            ContextualCompressionProcessor compressionProcessor) {

        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(filteredDocumentRetriever)
                .documentPostProcessors(compressionProcessor)
                .build();
    }
}