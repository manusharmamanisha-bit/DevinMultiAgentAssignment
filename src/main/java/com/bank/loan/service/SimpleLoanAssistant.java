package com.bank.loan.service;

import com.bank.loan.dto.EligibilityResponse;
import com.bank.loan.dto.RecommendationResponse;
import com.bank.loan.tool.LoanEligibilityTool;
import com.bank.loan.tool.PolicyQATool;
import com.bank.loan.tool.RecommendationTool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class SimpleLoanAssistant {

    private final PolicyQATool policyQATool;
    private final LoanEligibilityTool eligibilityTool;
    private final RecommendationTool recommendationTool;

    private static final Pattern AMOUNT_PATTERN = Pattern.compile("(?i)(?:Rs\\.?|₹)?\\s*([\\d,]+(?:\\.\\d+)?(?:\\s*lakh|lakhs)?)");

    public String process(String message) {
        String lower = message.toLowerCase();

        if (containsAny(lower, "eligible", "eligibility")) {
            ApplicantInfo info = extractInfo(message);
            if (!info.isComplete()) {
                return "To check eligibility, please provide: name, age, salary, loan amount, credit score, and loan type (PERSONAL or HOME).";
            }
            EligibilityResponse response = eligibilityTool.checkLoanEligibility(
                    info.name, info.age, info.salary, info.loanAmount, info.creditScore, info.loanType);
            return formatEligibilityResponse(response);
        }

        if (containsAny(lower, "recommend", "improve", "why was", "rejected", "what should", "next steps")) {
            ApplicantInfo info = extractInfo(message);
            if (!info.isComplete()) {
                return "To provide recommendations, please provide: name, age, salary, loan amount, credit score, and loan type (PERSONAL or HOME).";
            }
            RecommendationResponse response = recommendationTool.getRecommendations(
                    info.name, info.age, info.salary, info.loanAmount, info.creditScore, info.loanType);
            return formatRecommendationResponse(response);
        }

        // Default: policy Q&A
        String retrieved = policyQATool.answerPolicyQuestion(message);
        return "Based on our policy documents:\n\n" + retrieved;
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private ApplicantInfo extractInfo(String message) {
        ApplicantInfo info = new ApplicantInfo();
        info.name = "Applicant";
        info.loanType = "PERSONAL";
        String lower = message.toLowerCase();

        info.age = extractAge(message);
        info.creditScore = extractCreditScore(message);
        info.salary = extractAmountNearKeyword(message, "salary", "income");
        info.loanAmount = extractLoanAmount(message);

        if (info.salary < 0 && info.loanAmount < 0) {
            // Try to infer from remaining amounts
            assignAmountsFromContext(message, info);
        }

        if (message.toLowerCase().contains("home loan") || message.toLowerCase().contains("home")) {
            info.loanType = "HOME";
        }

        return info;
    }

    private int extractAge(String message) {
        Matcher matcher = Pattern.compile("(?i)\\b(?:age|aged?)\\s*(?:is|of|about)?\\s*:?\\s*(\\d+)\\b").matcher(message);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return 30; // default age
    }

    private int extractCreditScore(String message) {
        Matcher matcher = Pattern.compile("(?i)\\b(?:credit\\s*score|cibil)\\s*(?:is|of|about)?\\s*:?\\s*(\\d+)\\b").matcher(message);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return -1;
    }

    private double extractAmountNearKeyword(String message, String... keywords) {
        String lower = message.toLowerCase();
        int earliestPos = Integer.MAX_VALUE;
        String bestMatch = null;

        Matcher matcher = AMOUNT_PATTERN.matcher(message);
        while (matcher.find()) {
            String match = matcher.group(1);
            for (String keyword : keywords) {
                int keywordPos = lower.indexOf(keyword.toLowerCase());
                if (keywordPos >= 0 && matcher.start() > keywordPos) {
                    int distance = matcher.start() - keywordPos;
                    if (distance < earliestPos) {
                        earliestPos = distance;
                        bestMatch = match;
                    }
                }
            }
        }
        return bestMatch != null ? parseAmount(bestMatch) : -1;
    }

    private double extractLoanAmount(String message) {
        String lower = message.toLowerCase();
        Matcher matcher = AMOUNT_PATTERN.matcher(message);
        double amountAfterLoan = -1;
        double amountBeforeLoan = -1;

        while (matcher.find()) {
            String match = matcher.group(1);
            // amount before the word "loan"
            int loanPos = lower.indexOf("loan", matcher.end());
            if (loanPos > 0 && (loanPos - matcher.end()) < 20) {
                amountBeforeLoan = parseAmount(match);
                break;
            }
            // amount after "loan amount" / "loan of" / "loan"
            int amountStart = matcher.start();
            int keywordPos = lower.lastIndexOf("loan", amountStart);
            if (keywordPos >= 0 && (amountStart - keywordPos) < 30) {
                amountAfterLoan = parseAmount(match);
            }
        }
        return amountBeforeLoan > 0 ? amountBeforeLoan : amountAfterLoan;
    }

    private void assignAmountsFromContext(String message, ApplicantInfo info) {
        // Heuristic: in "salary X and loan Y", first amount is salary, second is loan
        Matcher matcher = AMOUNT_PATTERN.matcher(message);
        java.util.List<Double> amounts = new java.util.ArrayList<>();
        while (matcher.find()) {
            amounts.add(parseAmount(matcher.group(1)));
        }
        if (amounts.size() >= 2) {
            if (info.salary < 0) info.salary = amounts.get(0);
            if (info.loanAmount < 0) info.loanAmount = amounts.get(1);
        } else if (amounts.size() == 1) {
            if (info.loanAmount < 0) info.loanAmount = amounts.get(0);
        }
    }

    private double parseAmount(String amount) {
        String cleaned = amount.replace(",", "").replace("₹", "").replace("Rs", "").replace(" ", "");
        // Convert lakhs to actual amount if present (e.g., "4 lakh" -> 400000)
        if (cleaned.toLowerCase().contains("lakh")) {
            String num = cleaned.toLowerCase().replace("lakh", "").replace("lakhs", "").trim();
            return Double.parseDouble(num) * 100000;
        }
        return Double.parseDouble(cleaned);
    }

    private String formatEligibilityResponse(EligibilityResponse response) {
        StringBuilder sb = new StringBuilder();
        sb.append("Applicant: ").append(response.getApplicantName()).append("\n");
        sb.append("Decision: ").append(response.getDecision()).append("\n\n");
        sb.append("Reasons:\n");
        for (String reason : response.getReasons()) {
            sb.append("- ").append(reason).append("\n");
        }
        if (!response.getRejectionReasons().isEmpty()) {
            sb.append("\nRejection Reasons:\n");
            for (String reason : response.getRejectionReasons()) {
                sb.append("- ").append(reason).append("\n");
            }
        }
        sb.append("\nNext Steps:\n");
        for (String step : response.getNextSteps()) {
            sb.append("- ").append(step).append("\n");
        }
        return sb.toString();
    }

    private String formatRecommendationResponse(RecommendationResponse response) {
        StringBuilder sb = new StringBuilder();
        sb.append(response.getSummary()).append("\n\n");
        sb.append("Recommendations:\n");
        for (int i = 0; i < response.getRecommendations().size(); i++) {
            sb.append(i + 1).append(". ").append(response.getRecommendations().get(i)).append("\n");
        }
        sb.append("\n").append(response.getNextSteps());
        return sb.toString();
    }

    private static class ApplicantInfo {
        String name = "Applicant";
        int age = -1;
        double salary = -1;
        double loanAmount = -1;
        int creditScore = -1;
        String loanType = "PERSONAL";

        boolean isComplete() {
            return age > 0 && salary >= 0 && loanAmount >= 0 && creditScore >= 0;
        }
    }
}
