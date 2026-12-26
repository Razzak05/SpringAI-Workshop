package com.razzak.java_ai_workshop.rag.advancedrag.hybrid;

import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class HybridDocumentRetriever implements DocumentRetriever {

    private static final int CANDIDATE_COUNT = 20;
    private static final int FINAL_COUNT = 8;
    private static final int RRF_CONSTANT = 60;

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;
    private final JsonMapper jsonMapper;

    public HybridDocumentRetriever(VectorStore vectorStore, JdbcTemplate jdbcTemplate, JsonMapper jsonMapper) {
        this.vectorStore = vectorStore;
        this.jdbcTemplate = jdbcTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public List<Document> retrieve(Query query) {

        String question = query.text();

        // 1. Vector retrieval
        List<Document> vectorResults = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(CANDIDATE_COUNT)
                        .build()
        );

        // 2. Keyword retrieval
        List<Document> keywordResults = performKeywordSearch(question);

        // 3. Combine both result lists using RRF
        Map<String, Double> scores = new HashMap<>();
        Map<String, Document> documents = new HashMap<>();

        addRrfScores(vectorResults, scores, documents);
        addRrfScores(keywordResults, scores, documents);

        // 4. Sort by combined RRF score
        return scores.entrySet()
                .stream()
                .sorted(
                        Map.Entry.<String, Double>comparingByValue()
                                .reversed()
                                .thenComparing(Map.Entry::getKey)
                )
                .limit(FINAL_COUNT)
                .map(entry -> documents.get(entry.getKey()))
                .toList();
    }

    private List<Document> performKeywordSearch(String question) {

        String sql = """
                SELECT
                    id::text AS id,
                    content,
                    metadata::text AS metadata
                FROM public.vector_store
                WHERE content_tsv @@
                      websearch_to_tsquery('english', ?)
                ORDER BY ts_rank_cd(
                    content_tsv,
                    websearch_to_tsquery('english', ?)
                ) DESC
                LIMIT ?
                """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new Document(
                        rs.getString("id"),
                        rs.getString("content"),
                        readMetadata(rs.getString("metadata"))
                ),
                question,
                question,
                CANDIDATE_COUNT
        );
    }

    private Map<String, Object> readMetadata(String metadataJson) {

        // The metadata column can be NULL
        if (metadataJson == null) {
            return new HashMap<>();
        }

        try {
            return jsonMapper.readValue(
                    metadataJson,
                    new TypeReference<Map<String, Object>>() {}
            );
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to read document metadata", exception);
        }
    }

    private void addRrfScores(List<Document> results, Map<String, Double> scores, Map<String, Document> documents) {

        for (int i = 0; i < results.size(); i++) {
            Document document = results.get(i);

            int rank = i + 1;
            double rrfScore = 1.0 / (RRF_CONSTANT + rank);

            scores.merge(document.getId(), rrfScore, Double::sum);
            documents.putIfAbsent(document.getId(), document);
        }
    }
}