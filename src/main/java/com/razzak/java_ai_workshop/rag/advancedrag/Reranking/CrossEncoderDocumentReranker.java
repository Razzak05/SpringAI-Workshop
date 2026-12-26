
package com.razzak.java_ai_workshop.rag.advancedrag.Reranking;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.postretrieval.document.DocumentPostProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;

@Component
public class CrossEncoderDocumentReranker implements DocumentPostProcessor {

    private static final Logger log =
            LoggerFactory.getLogger(CrossEncoderDocumentReranker.class);

    private static final String MODEL = "rerank-v5.0-pro";
    private static final int TOP_N = 5;

    private final RestClient restClient;

    public CrossEncoderDocumentReranker(RestClient.Builder restClientBuilder, @Value("${cohere.api-key}") String apiKey) {

        this.restClient = restClientBuilder
                .baseUrl("https://api.cohere.com")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Override
    public List<Document> process(Query query, List<Document> documents) {

        if (documents == null || documents.isEmpty()) {
            return List.of();
        }

        List<String> documentContents = documents.stream()
                .map(Document::getText)
                .toList();

        RerankRequest request = new RerankRequest(
                MODEL,
                query.text(),
                documentContents,
                Math.min(TOP_N, documents.size())
        );

        try {
            RerankResponse response = restClient.post()
                    .uri("/v2/rerank")
                    .body(request)
                    .retrieve()
                    .body(RerankResponse.class);

            if (response == null || response.results() == null) {
                return documents;
            }

            List<Document> rerankedDocuments = new ArrayList<>();

            for (RerankResult result : response.results()) {

                int index = result.index();

                if (index >= 0 && index < documents.size()) {
                    rerankedDocuments.add(documents.get(index));
                }
            }

            return rerankedDocuments.isEmpty() ? documents : rerankedDocuments;

        } catch (RestClientException exception) {

            log.warn("Cohere reranking failed. Using original document order.",
                    exception);

            return documents;
        }
    }

    private record RerankRequest(String model, String query, List<String> documents, @JsonProperty("top_n") int topN) {}

    private record RerankResponse(List<RerankResult> results) {}

    private record RerankResult(int index, @JsonProperty("relevance_score") double relevanceScore) {}
}
