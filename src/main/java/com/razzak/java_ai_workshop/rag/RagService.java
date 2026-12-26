package com.razzak.java_ai_workshop.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RagService {

    private static final String SYSTEM_PROMPT = """
            You are a helpful assistant.

            Answer questions using the provided context.

            If the context does not contain the answer,
            clearly state that you don't have enough
            information to answer.

            Do not invent facts.
            """;

    private final ChatClient chatClient;
    private final RetrievalAugmentationAdvisor retrievalAdvisor;

    public RagService(@Qualifier("ragChatClient") ChatClient chatClient, RetrievalAugmentationAdvisor retrievalAdvisor){
        this.chatClient = chatClient;
        this.retrievalAdvisor = retrievalAdvisor;
    }

    // Search across all documents
    public String askQuestion(String question){

        return chatClient.prompt()
                .advisors(retrievalAdvisor)
                .system(SYSTEM_PROMPT)
                .user(question)
                .call()
                .content();
    }

    // Search within a particular document
    public String askQuestion(String question, String source){

        var filterExpression = new FilterExpressionBuilder()
                .eq("source", source)
                .build();

        return chatClient.prompt()
                .advisors(a -> a
                        .advisors(retrievalAdvisor)
                        .params(Map.of(
                                VectorStoreDocumentRetriever.FILTER_EXPRESSION,
                                filterExpression
                        )))
                .system(SYSTEM_PROMPT)
                .user(question)
                .call()
                .content();
    }
}
