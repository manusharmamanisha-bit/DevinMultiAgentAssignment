package com.bank.loan.tool;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class PolicyQATool {

    private final ContentRetriever contentRetriever;

    @Tool("Answer questions about bank loan policies, credit score guidelines, and required documents. " +
            "Use this when the user asks about minimum salary, credit score requirements, documents required, " +
            "interest rates, tenure, or any policy-related question.")
    public String answerPolicyQuestion(String question) {
        log.info("Policy QA tool invoked for question: {}", question);
        List<Content> contents = contentRetriever.retrieve(dev.langchain4j.rag.query.Query.from(question));
        if (contents.isEmpty()) {
            return "I could not find specific information in the policy documents. Please contact the bank for more details.";
        }
        return contents.stream()
                .map(Content::textSegment)
                .map(segment -> "- " + segment.text())
                .collect(Collectors.joining("\n"));
    }
}
