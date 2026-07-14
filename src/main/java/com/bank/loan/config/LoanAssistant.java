package com.bank.loan.config;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface LoanAssistant {

    @SystemMessage({
            "You are a helpful AI Loan Eligibility Assistant for a bank.",
            "Your tasks are:",
            "1. Answer customer questions about loan products, policies, eligibility criteria, credit scores, documents, and interest rates using the policy documents.",
            "2. Check loan eligibility when the user provides applicant details.",
            "3. Explain why a loan may be approved or rejected based on bank rules.",
            "4. Provide personalized recommendations and next steps for applicants who are not eligible.",
            "5. Maintain context from the conversation to remember previous applicant details when the user refers to 'I' or 'my' or 'this customer'.",
            "Always be concise, professional, and accurate. If you do not have enough information, ask the user for the missing details."
    })
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
