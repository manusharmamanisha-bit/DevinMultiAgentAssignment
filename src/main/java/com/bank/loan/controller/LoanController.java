package com.bank.loan.controller;

import com.bank.loan.dto.ApplicantRequest;
import com.bank.loan.dto.EligibilityResponse;
import com.bank.loan.dto.RecommendationResponse;
import com.bank.loan.service.LoanEligibilityService;
import com.bank.loan.service.RecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loan")
@RequiredArgsConstructor
public class LoanController {

    private final LoanEligibilityService eligibilityService;
    private final RecommendationService recommendationService;

    @PostMapping("/eligibility")
    public ResponseEntity<EligibilityResponse> checkEligibility(@Valid @RequestBody ApplicantRequest request) {
        return ResponseEntity.ok(eligibilityService.checkEligibility(request));
    }

    @PostMapping("/recommendation")
    public ResponseEntity<RecommendationResponse> getRecommendations(@Valid @RequestBody ApplicantRequest request) {
        return ResponseEntity.ok(recommendationService.getRecommendations(request));
    }
}
