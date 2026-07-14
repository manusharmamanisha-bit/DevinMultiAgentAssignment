package com.bank.loan.tool;

import com.bank.loan.dto.ApplicantRequest;
import com.bank.loan.dto.RecommendationResponse;
import com.bank.loan.service.RecommendationService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecommendationTool {

    private final RecommendationService recommendationService;

    @Tool("Provide personalized recommendations for an applicant who is not currently eligible for a loan. " +
            "Use this when the user asks why a loan was rejected, how to improve eligibility, or what to do next.")
    public RecommendationResponse getRecommendations(
            String name,
            int age,
            double salary,
            double loanAmount,
            int creditScore,
            String loanType
    ) {
        log.info("Recommendation tool invoked for applicant: {}", name);
        ApplicantRequest request = new ApplicantRequest();
        request.setName(name);
        request.setAge(age);
        request.setSalary(salary);
        request.setLoanAmount(loanAmount);
        request.setCreditScore(creditScore);
        request.setLoanType(parseLoanType(loanType));
        return recommendationService.getRecommendations(request);
    }

    private com.bank.loan.dto.LoanType parseLoanType(String loanType) {
        if (loanType == null) {
            return com.bank.loan.dto.LoanType.PERSONAL;
        }
        try {
            return com.bank.loan.dto.LoanType.valueOf(loanType.toUpperCase());
        } catch (IllegalArgumentException e) {
            return com.bank.loan.dto.LoanType.PERSONAL;
        }
    }
}
