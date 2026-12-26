
package com.razzak.java_ai_workshop.rag.advancedrag.queryexpansion;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.ai.rag.preretrieval.query.expansion.QueryExpander;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QueryExpansionRagConfig {

    @Bean
    public QueryExpander queryExpander(ChatClient.Builder builder) {

        return MultiQueryExpander.builder()
                .chatClientBuilder(builder.build().mutate())
                .numberOfQueries(3)
                .includeOriginal(true)
                .build();
    }
}
