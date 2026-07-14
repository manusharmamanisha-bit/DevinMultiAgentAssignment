package com.bank.loan.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EligibilityResponse {

    private String applicantName;
    private boolean eligible;
    private String decision;
    private List<String> reasons;
    private List<String> rejectionReasons;
    private List<String> nextSteps;
}
