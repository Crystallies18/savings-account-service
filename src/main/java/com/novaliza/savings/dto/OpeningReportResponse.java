package com.novaliza.savings.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class OpeningReportResponse {

    private LocalDate periodFrom;
    private LocalDate periodTo;

    private long totalOpened;

    private BigDecimal totalInitialDeposit;

    private List<BranchOpening> branches;

    @Data
    @Builder
    public static class BranchOpening {

        private int rank;
        
        private String branchCode;
        private String branchName;
        private String city;

        private long openedCount;

        private long regularCount;
        private long payrollCount;
        private long businessCount;

        private BigDecimal totalInitialDeposit;
        private BigDecimal averageInitialDeposit;
        private BigDecimal share;

        private List<AccountItem> accounts;
    }

    @Data
    @Builder
    public static class AccountItem {

        private long rankInBranch;
        
        private String accountNumber;
        private String customerName;
        private String savingsType;
        
        private BigDecimal initialDeposit;
        
        private LocalDate openedAt;
    }
}