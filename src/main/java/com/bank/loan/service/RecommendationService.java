package com.bank.loan.service;

import com.bank.loan.dto.ApplicantRequest;
import com.bank.loan.dto.EligibilityResponse;
import com.bank.loan.dto.LoanType;
import com.bank.loan.dto.RecommendationResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RecommendationService {

    private static final int TARGET_CREDIT_SCORE = 700;
    private static final int TARGET_HOME_LOAN_CREDIT_SCORE = 750;
    private static final double TARGET_PERSONAL_SALARY = 30000;
    private static final double TARGET_HOME_SALARY = 50000;

    private final LoanEligibilityService eligibilityService;

    public RecommendationService(LoanEligibilityService eligibilityService) {
        this.eligibilityService = eligibilityService;
    }

    public RecommendationResponse getRecommendations(ApplicantRequest request) {
        EligibilityResponse eligibility = eligibilityService.checkEligibility(request);
        List<String> recommendations = new ArrayList<>();

        if (eligibility.isEligible()) {
            return RecommendationResponse.builder()
                    .eligible(true)
                    .summary("Congratulations! You are currently eligible for the " + request.getLoanType().toString().toLowerCase() + " loan.")
                    .recommendations(List.of("Proceed with document submission.", "Compare available interest rates.", "Choose a comfortable EMI tenure."))
                    .nextSteps("Submit the required documents through the loan application portal or nearest branch.")
                    .build();
        }

        if (request.getAge() < 21) {
            recommendations.add("Wait until you are at least 21 years old to apply for a loan.");
        }

        int targetScore = request.getLoanType() == LoanType.HOME ? TARGET_HOME_LOAN_CREDIT_SCORE : TARGET_CREDIT_SCORE;
        if (request.getCreditScore() < targetScore) {
            int gap = targetScore - request.getCreditScore();
            recommendations.add("Improve your credit score by at least " + gap + " points (target: " + targetScore + "+).");
            recommendations.add("Pay all credit card bills and EMIs on time and keep credit utilization below 30%.");
            recommendations.add("Avoid applying for multiple loans/credit cards in a short period.");
        }

        double targetSalary = request.getLoanType() == LoanType.HOME ? TARGET_HOME_SALARY : TARGET_PERSONAL_SALARY;
        if (request.getSalary() < targetSalary) {
            recommendations.add("Increase your monthly salary or include a co-applicant with stable income.");
            recommendations.add("Reduce existing liabilities to improve debt-to-income ratio.");
        }

        int multiplier = request.getLoanType() == LoanType.HOME ? 60 : 10;
        double maxAllowed = request.getSalary() * multiplier;
        if (request.getLoanAmount() > maxAllowed) {
            recommendations.add("Reduce the requested loan amount to within " + multiplier + "x your monthly salary (max Rs. " +
                    String.format("%,.0f", maxAllowed) + ").");
        }

        recommendations.add("Reapply after 3-6 months once the above improvements are made.");
        recommendations.add("Regularly monitor your credit report and clear any overdue accounts.");

        return RecommendationResponse.builder()
                .eligible(false)
                .summary("Currently not eligible for the " + request.getLoanType().toString().toLowerCase() + " loan.")
                .recommendations(recommendations)
                .nextSteps("Work on the above recommendations and reapply once the criteria are met.")
                .build();
    }
}
