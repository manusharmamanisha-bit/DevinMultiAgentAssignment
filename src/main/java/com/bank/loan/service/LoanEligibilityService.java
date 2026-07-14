package com.bank.loan.service;

import com.bank.loan.dto.ApplicantRequest;
import com.bank.loan.dto.EligibilityResponse;
import com.bank.loan.dto.LoanType;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LoanEligibilityService {

    private static final int MIN_AGE = 21;
    private static final int MIN_PERSONAL_LOAN_CREDIT_SCORE = 700;
    private static final int MIN_HOME_LOAN_CREDIT_SCORE = 750;
    private static final double MIN_PERSONAL_SALARY = 30000;
    private static final double MIN_HOME_SALARY = 50000;
    private static final int PERSONAL_LOAN_MULTIPLIER = 10;
    private static final int HOME_LOAN_MULTIPLIER = 60;

    public EligibilityResponse checkEligibility(ApplicantRequest request) {
        List<String> satisfiedReasons = new ArrayList<>();
        List<String> rejectionReasons = new ArrayList<>();

        checkAge(request, satisfiedReasons, rejectionReasons);
        checkSalary(request, satisfiedReasons, rejectionReasons);
        checkCreditScore(request, satisfiedReasons, rejectionReasons);
        checkLoanAmount(request, satisfiedReasons, rejectionReasons);

        boolean eligible = rejectionReasons.isEmpty();

        List<String> allReasons = new ArrayList<>(satisfiedReasons);
        List<String> nextSteps = new ArrayList<>();

        if (eligible) {
            nextSteps.add("Submit the loan application with required documents.");
            nextSteps.add("Bank will verify income and documents (3-5 working days for personal loan).");
            nextSteps.add("Sign the loan agreement after approval.");
        } else {
            nextSteps.add("Review the rejection reasons above.");
            nextSteps.add("Improve the highlighted criteria and reapply.");
        }

        return EligibilityResponse.builder()
                .applicantName(request.getName())
                .eligible(eligible)
                .decision(eligible ? "Eligible" : "Not Eligible")
                .reasons(allReasons)
                .rejectionReasons(rejectionReasons)
                .nextSteps(nextSteps)
                .build();
    }

    private void checkAge(ApplicantRequest request, List<String> satisfied, List<String> rejected) {
        if (request.getAge() >= MIN_AGE) {
            satisfied.add("Age criteria satisfied (>= " + MIN_AGE + ")");
        } else {
            rejected.add("Age criteria not satisfied. Required >= " + MIN_AGE + ", provided " + request.getAge());
        }
    }

    private void checkSalary(ApplicantRequest request, List<String> satisfied, List<String> rejected) {
        double minSalary = request.getLoanType() == LoanType.HOME ? MIN_HOME_SALARY : MIN_PERSONAL_SALARY;
        if (request.getSalary() >= minSalary) {
            satisfied.add("Salary criteria satisfied (>= Rs. " + String.format("%,.0f", minSalary) + ")");
        } else {
            rejected.add("Salary criteria not satisfied. Required >= Rs. " + String.format("%,.0f", minSalary) +
                    ", provided Rs. " + String.format("%,.0f", request.getSalary()));
        }
    }

    private void checkCreditScore(ApplicantRequest request, List<String> satisfied, List<String> rejected) {
        int minScore = request.getLoanType() == LoanType.HOME ? MIN_HOME_LOAN_CREDIT_SCORE : MIN_PERSONAL_LOAN_CREDIT_SCORE;
        if (request.getCreditScore() >= minScore) {
            satisfied.add("Credit score acceptable (>= " + minScore + ")");
        } else {
            rejected.add("Credit score not acceptable. Required >= " + minScore + ", provided " + request.getCreditScore());
        }
    }

    private void checkLoanAmount(ApplicantRequest request, List<String> satisfied, List<String> rejected) {
        int multiplier = request.getLoanType() == LoanType.HOME ? HOME_LOAN_MULTIPLIER : PERSONAL_LOAN_MULTIPLIER;
        double maxAllowed = request.getSalary() * multiplier;
        if (request.getLoanAmount() <= maxAllowed) {
            satisfied.add("Loan amount within allowed limit (<= " + multiplier + "x monthly salary)");
        } else {
            rejected.add("Loan amount exceeds allowed limit. Maximum = " + multiplier + "x monthly salary (Rs. " +
                    String.format("%,.0f", maxAllowed) + "), requested Rs. " + String.format("%,.0f", request.getLoanAmount()));
        }
    }
}
