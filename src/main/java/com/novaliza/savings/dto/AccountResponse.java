package com.novaliza.savings.dto;

import com.novaliza.savings.entity.SavingsAccount;
import com.novaliza.savings.entity.SavingsType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class AccountResponse {

    private String accountNumber;
    private String customerName;
    private String branchCode;
    private String branchName;
    private SavingsType savingsType;
    private BigDecimal initialDeposit;
    private LocalDate openedAt;
    private boolean active;

    public static AccountResponse from(SavingsAccount account) {
        return AccountResponse.builder()
                .accountNumber(account.getAccountNumber())
                .customerName(account.getCustomerName())
                .branchCode(account.getBranch().getBranchCode())
                .branchName(account.getBranch().getBranchName())
                .savingsType(account.getSavingsType())
                .initialDeposit(account.getInitialDeposit())
                .openedAt(account.getOpenedAt())
                .active(account.isActive())
                .build();
    }
}