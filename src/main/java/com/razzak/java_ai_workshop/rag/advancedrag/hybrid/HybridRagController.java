
package com.razzak.java_ai_workshop.rag.advancedrag.hybrid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hybrid-rag")
public class HybridRagController {

    private final HybridRagService hybridRagService;

    public HybridRagController(HybridRagService hybridRagService) {
        this.hybridRagService = hybridRagService;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {

        return hybridRagService.chat(message);
    }
}
