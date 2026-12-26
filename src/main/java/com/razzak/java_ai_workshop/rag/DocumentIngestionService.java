package com.razzak.java_ai_workshop.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class DocumentIngestionService {

    private final ResourcePatternResolver resourceResolver;
    private final VectorStore vectorStore;
    private final TokenTextSplitter textSplitter;

    public DocumentIngestionService(ResourcePatternResolver resourceResolver, VectorStore vectorStore) {
        this.resourceResolver = resourceResolver;
        this.vectorStore = vectorStore;

        this.textSplitter = TokenTextSplitter.builder()
                .withChunkSize(800)
                .withChunkOverlap(100)
                .withMinChunkSizeChars(350)
                .withMinChunkLengthToEmbed(10)
                .build();
    }

    public Map<String, Object> ingestDocuments() throws Exception {
        List<Document> documents = new ArrayList<>();

        // 1. Read all PDF files
        Resource[] pdfFiles = resourceResolver.getResources("classpath*:/documents/*.pdf");
        for (Resource resource : pdfFiles) {
            PagePdfDocumentReader reader = new PagePdfDocumentReader(
                    resource,
                    PdfDocumentReaderConfig.builder().withPagesPerDocument(1).build()
            );

            String filename = resource.getFilename();
            List<Document> pages = reader.read();
            for (Document doc : pages) {
                if (filename != null) {
                    doc.getMetadata().put("source", filename);
                }
                documents.add(doc);
            }
        }

        // 2. Read all TXT files
        Resource[] txtFiles = resourceResolver.getResources("classpath*:/documents/*.txt");
        for (Resource resource : txtFiles) {
            TextReader reader = new TextReader(resource);

            String filename = resource.getFilename();
            List<Document> textDocuments = reader.read();
            for (Document doc : textDocuments) {
                if (filename != null) {
                    doc.getMetadata().put("source", filename);
                }
                documents.add(doc);
            }
        }

        if (documents.isEmpty()) {
            throw new IllegalStateException("No documents found in resources/documents");
        }

        // 3. Split documents into chunks
        List<Document> chunks = textSplitter.apply(documents);
        if (chunks.isEmpty()) {
            throw new IllegalStateException("No chunks generated from documents");
        }

        // 4. Deterministic IDs for idempotent upserts, then embed and save to PGVector
        List<Document> keyedChunks = withDeterministicIds(chunks);
        vectorStore.add(keyedChunks);

        return Map.of(
                "totalDocuments", documents.size(),
                "totalChunks", keyedChunks.size(),
                "message", "Documents ingested successfully"
        );
    }

    private List<Document> withDeterministicIds(List<Document> chunks) {
        Map<String, Integer> perSourceIndex = new HashMap<>();
        List<Document> keyed = new ArrayList<>(chunks.size());

        for (Document chunk : chunks) {
            String source = String.valueOf(chunk.getMetadata().getOrDefault("source", "unknown"));
            int chunkIndex = perSourceIndex.merge(source, 0, (prev, ignored) -> prev + 1);
            chunk.getMetadata().put("chunk_index", chunkIndex);

            String rawKey = source + ":" + chunkIndex;
            String id = UUID.nameUUIDFromBytes(rawKey.getBytes(StandardCharsets.UTF_8)).toString();
            keyed.add(new Document(id, chunk.getText(), chunk.getMetadata()));
        }
        return keyed;
    }
}