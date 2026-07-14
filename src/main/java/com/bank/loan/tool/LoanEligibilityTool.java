package com.bank.loan.tool;

import com.bank.loan.dto.ApplicantRequest;
import com.bank.loan.dto.EligibilityResponse;
import com.bank.loan.service.LoanEligibilityService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoanEligibilityTool {

    private final LoanEligibilityService eligibilityService;

    @Tool("Check whether a customer is eligible for a loan based on age, salary, credit score, and requested loan amount. " +
            "Use this when the user provides customer details and asks about eligibility.")
    public EligibilityResponse checkLoanEligibility(
            String name,
            int age,
            double salary,
            double loanAmount,
            int creditScore,
            String loanType
    ) {
        log.info("Eligibility tool invoked for applicant: {}", name);
        ApplicantRequest request = new ApplicantRequest();
        request.setName(name);
        request.setAge(age);
        request.setSalary(salary);
        request.setLoanAmount(loanAmount);
        request.setCreditScore(creditScore);
        request.setLoanType(parseLoanType(loanType));
        return eligibilityService.checkEligibility(request);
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
