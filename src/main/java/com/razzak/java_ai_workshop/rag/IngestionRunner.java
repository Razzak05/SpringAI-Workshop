package com.razzak.java_ai_workshop.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class IngestionRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(IngestionRunner.class);

    private final DocumentIngestionService ingestionService;
    private final boolean ingestOnStartup;

    public IngestionRunner(DocumentIngestionService ingestionService, @Value("${app.rag.ingest-on-startup:false}") boolean ingestOnStartup) {
        this.ingestionService = ingestionService;
        this.ingestOnStartup = ingestOnStartup;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!ingestOnStartup) {
            log.info("Skipping startup ingestion (app.rag.ingest-on-startup=false)");
            return;
        }
        Map<String, Object> result = ingestionService.ingestDocuments();
        log.info("Startup ingestion result: {}", result);
    }
}