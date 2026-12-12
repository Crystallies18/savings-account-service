package com.novaliza.savings.dto;

import com.novaliza.savings.entity.SavingsType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OpenAccountRequest {

    @NotBlank(message = "accountNumber is required")
    @Pattern(regexp = "\\d{10}", message = "accountNumber must be exactly 10 digits")
    private String accountNumber;

    @NotBlank(message = "customerName is required")
    @Size(max = 80, message = "customerName is too long")
    private String customerName;

    @NotBlank(message = "branchCode is required")
    private String branchCode;

    @NotNull(message = "savingsType is required")
    private SavingsType savingsType;

    @NotNull(message = "initialDeposit is required")
    @DecimalMin(value = "0.00", message = "initialDeposit cannot be negative")
    private BigDecimal initialDeposit;
}