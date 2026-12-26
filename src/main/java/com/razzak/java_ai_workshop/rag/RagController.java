package com.razzak.java_ai_workshop.rag;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService){
        this.ragService = ragService;
    }

    @GetMapping("/ask")
    public String askQuestion(@RequestParam String question, @RequestParam(required = false) String source){

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Question must not be blank.");
        }

        if(source == null || source.isBlank()){
            return ragService.askQuestion(question);
        }

        return ragService.askQuestion(question, source);
    }

}
