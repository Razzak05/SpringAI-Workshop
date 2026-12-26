package com.razzak.java_ai_workshop.rag.advancedrag.parentchild;

import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.*;

@Component
public class ParentChildDocumentRetriever implements DocumentRetriever {

    private static final int CANDIDATE_COUNT = 20;
    private static final int FINAL_COUNT = 8;
    private static final int RRF_CONSTANT = 60;

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;
    private final JsonMapper jsonMapper;

    public ParentChildDocumentRetriever(
            VectorStore vectorStore,
            JdbcTemplate jdbcTemplate,
            JsonMapper jsonMapper) {

        this.vectorStore = vectorStore;
        this.jdbcTemplate = jdbcTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public List<Document> retrieve(Query query) {

        String question = query.text();

        List<Document> vectorResults = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(CANDIDATE_COUNT)
                        .filterExpression("rag_type == 'parent-child'")
                        .build()
        );

        List<Document> keywordResults = performKeywordSearch(question);

        Map<String, Double> scores = new HashMap<>();
        Map<String, Document> documents = new HashMap<>();

        addRrfScores(vectorResults, scores, documents);
        addRrfScores(keywordResults, scores, documents);

        List<Document> matchingChildren = scores.entrySet()
                .stream()
                .sorted(
                        Map.Entry.<String, Double>comparingByValue()
                                .reversed()
                                .thenComparing(Map.Entry::getKey)
                )
                .limit(FINAL_COUNT)
                .map(entry -> documents.get(entry.getKey()))
                .toList();

        Set<String> parentIds = new LinkedHashSet<>();

        for (Document child : matchingChildren) {

            Object parentId = child.getMetadata().get("parent_id");

            if (parentId != null) {
                parentIds.add(parentId.toString());
            }
        }

        if (parentIds.isEmpty()) {
            return List.of();
        }

        return fetchParents(parentIds);
    }

    private List<Document> performKeywordSearch(String question) {

        String sql = """
                SELECT
                    id::text AS id,
                    content,
                    metadata::text AS metadata
                FROM public.vector_store
                WHERE metadata->>'rag_type' = 'parent-child'
                  AND content_tsv @@ websearch_to_tsquery('english', ?)
                ORDER BY ts_rank_cd(
                    content_tsv,
                    websearch_to_tsquery('english', ?)
                ) DESC
                LIMIT ?
                """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {

                    Map<String, Object> metadata;

                    try {
                        metadata = jsonMapper.readValue(
                                rs.getString("metadata"),
                                new TypeReference<Map<String, Object>>() {}
                        );
                    } catch (Exception exception) {
                        throw new IllegalStateException(
                                "Failed to read child metadata",
                                exception
                        );
                    }

                    return new Document(
                            rs.getString("id"),
                            rs.getString("content"),
                            metadata
                    );
                },
                question,
                question,
                CANDIDATE_COUNT
        );
    }

    private void addRrfScores(
            List<Document> results,
            Map<String, Double> scores,
            Map<String, Document> documents) {

        for (int i = 0; i < results.size(); i++) {

            Document document = results.get(i);

            int rank = i + 1;
            double score = 1.0 / (RRF_CONSTANT + rank);

            scores.merge(document.getId(), score, Double::sum);
            documents.putIfAbsent(document.getId(), document);
        }
    }

    private List<Document> fetchParents(Set<String> parentIds) {

        String placeholders = String.join(
                ",",
                Collections.nCopies(parentIds.size(), "?")
        );

        String sql = """
                SELECT id, source, content
                FROM rag_parent_documents
                WHERE id IN (%s)
                """.formatted(placeholders);

        List<Document> fetchedParents = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {

                    Map<String, Object> metadata = new HashMap<>();
                    metadata.put("source", rs.getString("source"));

                    return new Document(
                            rs.getString("id"),
                            rs.getString("content"),
                            metadata
                    );
                },
                parentIds.toArray()
        );

        Map<String, Document> parentsById = new HashMap<>();

        for (Document parent : fetchedParents) {
            parentsById.put(parent.getId(), parent);
        }

        List<Document> orderedParents = new ArrayList<>();

        for (String parentId : parentIds) {

            Document parent = parentsById.get(parentId);

            if (parent == null) {
                throw new IllegalStateException(
                        "Parent document not found: " + parentId
                );
            }

            orderedParents.add(parent);
        }

        return orderedParents;
    }
}