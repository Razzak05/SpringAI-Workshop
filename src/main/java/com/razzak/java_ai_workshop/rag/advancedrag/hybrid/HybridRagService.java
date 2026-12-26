package com.razzak.java_ai_workshop.rag.advancedrag.hybrid;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class HybridRagService {

    private final ChatClient chatClient;

    public HybridRagService(@Qualifier("hybridRagChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String chat(String question) {

        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}