package com.razzak.java_ai_workshop.rag.advancedrag.filteringcompression;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.postretrieval.document.DocumentPostProcessor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ContextualCompressionProcessor implements DocumentPostProcessor {

    private static final Logger log =
            LoggerFactory.getLogger(ContextualCompressionProcessor.class);

    private final ChatClient chatClient;

    public ContextualCompressionProcessor(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public List<Document> process(Query query, List<Document> documents) {

        if (documents == null || documents.isEmpty()) {
            return List.of();
        }

        List<Document> compressedDocuments = new ArrayList<>();

        for (Document document : documents) {

            try {
                String compressedContent = chatClient.prompt()
                        .system("""
                                You are a contextual compression system.

                                Extract only the information relevant to the user's question.

                                Rules:
                                1. Preserve the original meaning.
                                2. Preserve important conditions, exceptions and dates.
                                3. Do not invent or assume information.
                                4. Prefer exact sentences from the document.
                                5. Do not answer the user's question.
                                6. If nothing is relevant, return exactly:
                                   NO_RELEVANT_CONTENT
                                7. Return only the extracted content.
                                """)
                        .user(user -> user
                                .text("""
                                        Question:
                                        {question}

                                        Document:
                                        {document}
                                        """)
                                .param("question", query.text())
                                .param("document", document.getText()))
                        .call()
                        .content();

                if (compressedContent == null
                        || compressedContent.isBlank()
                        || compressedContent.trim().equalsIgnoreCase(
                        "NO_RELEVANT_CONTENT")) {
                    continue;
                }

                Document compressedDocument = document.mutate()
                        .text(compressedContent.trim())
                        .build();

                compressedDocuments.add(compressedDocument);

            } catch (Exception exception) {

                log.warn(
                        "Compression failed for document {}. Keeping original document.",
                        document.getId(),
                        exception
                );

                compressedDocuments.add(document);
            }
        }

        return compressedDocuments;
    }
}