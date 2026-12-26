
package com.razzak.java_ai_workshop.rag.advancedrag.Reranking;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class RerankingRagService {

    private final ChatClient chatClient;

    public RerankingRagService(@Qualifier("rerankingRagChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String chat(String message) {

        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}
