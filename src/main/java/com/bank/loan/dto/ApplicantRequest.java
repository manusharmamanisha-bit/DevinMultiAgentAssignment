package com.bank.loan.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplicantRequest {

    @NotBlank
    private String name;

    @NotNull
    @Min(18)
    private Integer age;

    @NotNull
    @Min(0)
    private Double salary;

    @NotNull
    @Min(0)
    private Double loanAmount;

    @NotNull
    @Min(300)
    private Integer creditScore;

    private LoanType loanType = LoanType.PERSONAL;
}
