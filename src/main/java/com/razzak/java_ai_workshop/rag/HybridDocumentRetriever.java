
package com.razzak.java_ai_workshop.rag;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class HybridDocumentRetriever implements DocumentRetriever {

    private static final int RRF_K = 60;
    private static final int CANDIDATE_COUNT = 10;
    private static final int FINAL_RESULT_COUNT = 5;

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public HybridDocumentRetriever(
            VectorStore vectorStore,
            JdbcTemplate jdbcTemplate,
            ObjectMapper objectMapper) {

        this.vectorStore = vectorStore;
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<Document> retrieve(Query query) {

        String question = query.text();

        // 1. Vector search
        List<Document> vectorResults = vectorStore.similaritySearch(
                        SearchRequest.builder()
                                .query(question)
                                .topK(CANDIDATE_COUNT)
                                .similarityThreshold(0.0)
                                .build()
                );

        // 2. Keyword search
        List<Document> keywordResults = searchByKeyword(question);

        // 3. Merge and rank using RRF
        Map<String, Document> documents = new LinkedHashMap<>();
        Map<String, Double> scores = new LinkedHashMap<>();

        addRanks(vectorResults, documents, scores);
        addRanks(keywordResults, documents, scores);

        // 4. Return the highest-ranking unique documents
        return documents.values()
                .stream()
                .sorted(
                        Comparator.comparingDouble(
                                (Document document) ->
                                        scores.get(document.getId())
                        ).reversed()
                )
                .limit(FINAL_RESULT_COUNT)
                .toList();
    }

    private List<Document> searchByKeyword(String question) {

        String sql = """
                SELECT
                    id::text AS id,
                    content,
                    metadata::text AS metadata
                FROM public.vector_store
                WHERE to_tsvector('english', content)
                    @@ websearch_to_tsquery('english', ?)
                ORDER BY ts_rank_cd(
                    to_tsvector('english', content),
                    websearch_to_tsquery('english', ?)
                ) DESC
                LIMIT ?
                """;

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNumber) -> {

                    String id = resultSet.getString("id");
                    String content = resultSet.getString("content");
                    String metadataJson =
                            resultSet.getString("metadata");

                    try {
                        Map<String, Object> metadata = objectMapper.readValue(
                                        metadataJson,
                                        new TypeReference<>() {}
                                );

                        return new Document(id, content, metadata);

                    } catch (Exception exception) {
                        throw new IllegalStateException(
                                "Failed to read document metadata",
                                exception
                        );
                    }
                },
                question,
                question,
                CANDIDATE_COUNT
        );
    }

    private void addRanks(List<Document> results, Map<String, Document> documents, Map<String, Double> scores) {

        int rank = 1;

        for (Document document : results) {

            documents.putIfAbsent(document.getId(), document);

            double rrfScore = 1.0 / (RRF_K + rank);

            scores.merge(
                    document.getId(),
                    rrfScore,
                    Double::sum
            );

            rank++;
        }
    }
}
