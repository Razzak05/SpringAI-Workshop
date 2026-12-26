package com.razzak.java_ai_workshop.rag.advancedrag.parentchild;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class ParentChildIngestionService {

    private final ResourcePatternResolver resourceResolver;
    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;

    private final TokenTextSplitter parentSplitter;
    private final TokenTextSplitter childSplitter;

    public ParentChildIngestionService(ResourcePatternResolver resourceResolver, VectorStore vectorStore, JdbcTemplate jdbcTemplate) {

        this.resourceResolver = resourceResolver;
        this.vectorStore = vectorStore;
        this.jdbcTemplate = jdbcTemplate;

        this.parentSplitter = TokenTextSplitter.builder()
                .withChunkSize(800)
                .withChunkOverlap(100)
                .withMinChunkSizeChars(350)
                .withMinChunkLengthToEmbed(10)
                .build();

        this.childSplitter = TokenTextSplitter.builder()
                .withChunkSize(200)
                .withChunkOverlap(40)
                .withMinChunkSizeChars(50)
                .withMinChunkLengthToEmbed(10)
                .build();
    }

    @Transactional
    public Map<String, Object> ingestDocuments() throws Exception {

        List<Document> documents = readDocuments();

        if (documents.isEmpty()) {
            throw new IllegalStateException("No documents found");
        }

        // 1. Create parent sections
        List<Document> parentChunks = parentSplitter.apply(documents);

        if (parentChunks.isEmpty()) {
            throw new IllegalStateException("No parent sections generated");
        }

        List<Document> parents = new ArrayList<>();
        List<Document> children = new ArrayList<>();

        Map<String, Integer> parentIndexes = new HashMap<>();

        // 2. Create parent IDs and child chunks
        for (Document parentChunk : parentChunks) {

            String source = String.valueOf(
                    parentChunk.getMetadata().getOrDefault("source", "unknown")
            );

            int parentIndex = parentIndexes.merge(source, 1, Integer::sum) - 1;

            String parentId = generateId(source + ":parent:" + parentIndex);

            Map<String, Object> parentMetadata = new HashMap<>();
            parentMetadata.put("source", source);
            parentMetadata.put("parent_index", parentIndex);

            Document parent = new Document(
                    parentId,
                    parentChunk.getText(),
                    parentMetadata
            );

            parents.add(parent);

            // 3. Split this parent into smaller child chunks
            List<Document> childChunks = childSplitter.apply(List.of(parent));

            for (int childIndex = 0; childIndex < childChunks.size(); childIndex++) {

                Document childChunk = childChunks.get(childIndex);

                Map<String, Object> childMetadata =
                        new HashMap<>(parentMetadata);

                childMetadata.put("rag_type", "parent-child");
                childMetadata.put("parent_id", parentId);
                childMetadata.put("child_index", childIndex);

                String childId = generateId(
                        parentId + ":child:" + childIndex
                );

                children.add(new Document(
                        childId,
                        childChunk.getText(),
                        childMetadata
                ));
            }
        }

        if (children.isEmpty()) {
            throw new IllegalStateException("No child chunks generated");
        }

        // 4. Remove previous Parent-Child records only
        vectorStore.delete("rag_type == 'parent-child'");

        jdbcTemplate.update("DELETE FROM rag_parent_documents");

        // 5. Save parent sections
        jdbcTemplate.batchUpdate(
                """
                INSERT INTO rag_parent_documents (id, source, content)
                VALUES (?, ?, ?)
                """,
                parents,
                500,
                (ps, parent) -> {
                    ps.setString(1, parent.getId());
                    ps.setString(
                            2,
                            String.valueOf(parent.getMetadata().get("source"))
                    );
                    ps.setString(3, parent.getText());
                }
        );

        // 6. Embed and save child chunks
        vectorStore.add(children);

        return Map.of(
                "totalDocuments", documents.size(),
                "totalParents", parents.size(),
                "totalChildren", children.size(),
                "message", "Parent-Child documents ingested successfully"
        );
    }

    private List<Document> readDocuments() throws Exception {

        List<Document> documents = new ArrayList<>();

        Resource[] pdfFiles =
                resourceResolver.getResources("classpath*:/documents/*.pdf");

        for (Resource resource : pdfFiles) {

            PagePdfDocumentReader reader = new PagePdfDocumentReader(
                    resource,
                    PdfDocumentReaderConfig.builder()
                            .withPagesPerDocument(1)
                            .build()
            );

            addSourceMetadata(reader.read(), resource, documents);
        }

        Resource[] txtFiles =
                resourceResolver.getResources("classpath*:/documents/*.txt");

        for (Resource resource : txtFiles) {

            TextReader reader = new TextReader(resource);

            addSourceMetadata(reader.read(), resource, documents);
        }

        return documents;
    }

    private void addSourceMetadata(
            List<Document> sourceDocuments,
            Resource resource,
            List<Document> destination) {

        String filename = resource.getFilename();

        for (Document document : sourceDocuments) {

            if (filename != null) {
                document.getMetadata().put("source", filename);
            }

            destination.add(document);
        }
    }

    private String generateId(String value) {

        return UUID.nameUUIDFromBytes(
                value.getBytes(StandardCharsets.UTF_8)
        ).toString();
    }
}