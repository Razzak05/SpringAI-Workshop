
package com.razzak.java_ai_workshop.advancedrag.hybrid;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class HybridSearchService {

    private final JdbcTemplate jdbcTemplate;

    public HybridSearchService(
            JdbcTemplate jdbcTemplate,
            EmbeddingModel embeddingModel) {

        this.jdbcTemplate = jdbcTemplate;
        this.embeddingModel = embeddingModel;
    }

    public List<Document> searchByKeyword(String query, int topK) {

        if (query == null || query.isBlank()) {
            return List.of();
        }

        String sql = """
                SELECT
                    document_id,
                    content,
                    ts_rank(
                        search_vector,
                        websearch_to_tsquery('english', ?)
                    ) AS score
                FROM hybrid_documents
                WHERE search_vector @@
                      websearch_to_tsquery('english', ?)
                ORDER BY score DESC
                LIMIT ?
                """;

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNumber) -> {

                    String documentId =
                            resultSet.getString("document_id");

                    String content =
                            resultSet.getString("content");

                    double score =
                            resultSet.getDouble("score");

                    return Document.builder()
                            .id(documentId)
                            .text(content)
                            .metadata(Map.of(
                                    "keywordScore", score,
                                    "retrievalType", "keyword"
                            ))
                            .build();
                },
                query,
                query,
                topK
        );
    }
}
