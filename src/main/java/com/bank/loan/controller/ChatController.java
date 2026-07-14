package com.bank.loan.controller;

import com.bank.loan.config.LoanAssistant;
import com.bank.loan.dto.ChatRequest;
import com.bank.loan.dto.ChatResponse;
import com.bank.loan.service.SimpleLoanAssistant;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final LoanAssistant loanAssistant;
    private final SimpleLoanAssistant simpleLoanAssistant;

    @Value("${langchain4j.anthropic.chat-model.api-key:}")
    private String anthropicApiKey;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        String answer;
        if (isAnthropicConfigured()) {
            try {
                answer = loanAssistant.chat(request.getSessionId(), request.getMessage());
            } catch (Exception e) {
                log.warn("Anthropic LLM call failed, falling back to rule-based assistant: {}", e.getMessage());
                answer = simpleLoanAssistant.process(request.getMessage());
            }
        } else {
            answer = simpleLoanAssistant.process(request.getMessage());
        }
        return ResponseEntity.ok(ChatResponse.builder()
                .answer(answer)
                .sessionId(request.getSessionId())
                .build());
    }

    private boolean isAnthropicConfigured() {
        return anthropicApiKey != null && !anthropicApiKey.isBlank() && !anthropicApiKey.equals("demo-key");
    }
}
