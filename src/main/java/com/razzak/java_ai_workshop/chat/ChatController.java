package com.razzak.java_ai_workshop.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.ai.chat.model.ChatResponse;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder builder){
        this.chatClient = builder.build();
    }

    @PostMapping("/chat")
    public String chat(@RequestBody ChatRequest request){

        return chatClient.prompt()
                .user(request.getMessage())
                .call()
                .content();
    }

    @PostMapping("/stream")
    public Flux<String> streamChat(@RequestBody ChatRequest request){

        return chatClient.prompt()
                .user(request.getMessage())
                .stream()
                .content();
    }

    @PostMapping("/chat-response")
    public ChatResponse chatResponse(@RequestBody ChatRequest request) {
        return  chatClient.prompt()
                .user(request.getMessage())
                .call()
                .chatResponse();
    }


}
