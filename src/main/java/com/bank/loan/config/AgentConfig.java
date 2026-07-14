package com.bank.loan.config;

import com.bank.loan.tool.LoanEligibilityTool;
import com.bank.loan.tool.PolicyQATool;
import com.bank.loan.tool.RecommendationTool;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.memory.chat.InMemoryChatMemoryStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        InMemoryChatMemoryStore store = new InMemoryChatMemoryStore();
        return memoryId -> MessageWindowChatMemory.builder()
                .maxMessages(20)
                .id(memoryId)
                .chatMemoryStore(store)
                .build();
    }

    @Bean
    public LoanAssistant loanAssistant(
            ChatLanguageModel chatLanguageModel,
            RetrievalAugmentor retrievalAugmentor,
            ChatMemoryProvider chatMemoryProvider,
            LoanEligibilityTool eligibilityTool,
            PolicyQATool policyQATool,
            RecommendationTool recommendationTool
    ) {
        return AiServices.builder(LoanAssistant.class)
                .chatLanguageModel(chatLanguageModel)
                .retrievalAugmentor(retrievalAugmentor)
                .chatMemoryProvider(chatMemoryProvider)
                .tools(eligibilityTool, policyQATool, recommendationTool)
                .build();
    }
}
