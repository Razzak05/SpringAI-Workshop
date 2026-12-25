
package com.razzak.java_ai_workshop.memory;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MemoryController {

    private final ChatClient chatClient;

    public MemoryController(@Qualifier("memoryChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/memory")
    public String memory(@RequestParam String message, @RequestParam String sessionId) {

        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }
}
