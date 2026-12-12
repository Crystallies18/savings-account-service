package com.novaliza.savings.repository;

import com.novaliza.savings.entity.SavingsAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface SavingsAccountRepository extends JpaRepository<SavingsAccount, Long> {

    boolean existsByAccountNumber(String accountNumber);

    Page<SavingsAccount> findByActiveTrueAndCustomerNameContainingIgnoreCase(String customerName, Pageable pageable);

    @Query(value = """
            SELECT b.branch_code AS branchCode,
                   b.branch_name AS branchName,
                   b.city        AS city,
                   COUNT(*)      AS openedCount,
                   SUM(CASE WHEN a.savings_type = 'REGULAR'  THEN 1 ELSE 0 END) AS regularCount,
                   SUM(CASE WHEN a.savings_type = 'PAYROLL'  THEN 1 ELSE 0 END) AS payrollCount,
                   SUM(CASE WHEN a.savings_type = 'BUSINESS' THEN 1 ELSE 0 END) AS businessCount,
                   SUM(a.initial_deposit)         AS totalInitialDeposit,
                   ROUND(AVG(a.initial_deposit), 2) AS averageInitialDeposit
            FROM savings_account a
            JOIN branch b ON b.branch_code = a.branch_code
            WHERE a.active = TRUE
              AND a.opened_at BETWEEN :from AND :to
            GROUP BY b.branch_code, b.branch_name, b.city
            ORDER BY openedCount DESC, b.branch_code
            """, nativeQuery = true)
    List<BranchOpening> summarizeOpenings(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query(value = """
            SELECT account_number  AS accountNumber,
                   customer_name   AS customerName,
                   branch_code     AS branchCode,
                   savings_type    AS savingsType,
                   initial_deposit AS initialDeposit,
                   opened_at       AS openedAt,
                   rank_in_branch  AS rankInBranch
            FROM (
                SELECT *,
                       RANK() OVER (PARTITION BY branch_code
                                    ORDER BY opened_at DESC, initial_deposit DESC) AS rank_in_branch
                FROM savings_account
                WHERE active = TRUE
                  AND opened_at BETWEEN :from AND :to
            ) AS ranked
            WHERE rank_in_branch <= :latestPerBranch
            ORDER BY branch_code, rank_in_branch
            """, nativeQuery = true)
    List<AccountRow> findLatestPerBranch(@Param("from") LocalDate from,
                                      @Param("to") LocalDate to,
                                      @Param("latestPerBranch") int latestPerBranch);

    interface BranchOpening {

        String getBranchCode();
        String getBranchName();
        String getCity();
        long getOpenedCount();
        long getRegularCount();
        long getPayrollCount();
        long getBusinessCount();
        BigDecimal getTotalInitialDeposit();
        BigDecimal getAverageInitialDeposit();
    }

    interface AccountRow {

        String getAccountNumber();
        String getCustomerName();
        String getBranchCode();
        String getSavingsType();
        BigDecimal getInitialDeposit();
        LocalDate getOpenedAt();
        long getRankInBranch();
    }
}