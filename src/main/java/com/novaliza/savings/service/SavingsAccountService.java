package com.novaliza.savings.service;

import com.novaliza.savings.dto.AccountResponse;
import com.novaliza.savings.dto.OpenAccountRequest;
import com.novaliza.savings.dto.OpeningReportResponse;
import com.novaliza.savings.dto.OpeningReportResponse.AccountItem;
import com.novaliza.savings.dto.OpeningReportResponse.BranchOpening;
import com.novaliza.savings.entity.Branch;
import com.novaliza.savings.entity.SavingsAccount;
import com.novaliza.savings.exception.BusinessException;
import com.novaliza.savings.repository.BranchRepository;
import com.novaliza.savings.repository.SavingsAccountRepository;
import com.novaliza.savings.util.MoneyUtil;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SavingsAccountService {
	
	@Value("${savings.max-top-per-branch:50}")
    private int maxTopPerBranch;

    private static final LocalDate EARLIEST = LocalDate.of(1900, 1, 1);
    private static final LocalDate LATEST = LocalDate.of(9999, 12, 31);

    private final SavingsAccountRepository repository;
    private final BranchRepository branchRepository;

    @Transactional
    public AccountResponse openAccount(OpenAccountRequest request) {
        if (repository.existsByAccountNumber(request.getAccountNumber())) {
            throw BusinessException.invalid("Account " + request.getAccountNumber() + " already exists");
        }
        Branch branch = branchRepository.findById(request.getBranchCode())
                .orElseThrow(() -> BusinessException.invalid(
                        "Branch " + request.getBranchCode() + " is not registered"));

        SavingsAccount account = new SavingsAccount();
        account.setAccountNumber(request.getAccountNumber());
        account.setCustomerName(request.getCustomerName().trim());
        account.setBranch(branch);
        account.setSavingsType(request.getSavingsType());
        account.setInitialDeposit(MoneyUtil.scale(request.getInitialDeposit()));

        return AccountResponse.from(repository.save(account));
    }

    @Transactional(readOnly = true)
    public Page<AccountResponse> searchAccounts(String name, Pageable pageable) {
        return repository
                .findByActiveTrueAndCustomerNameContainingIgnoreCase(name == null ? "" : name.trim(), pageable)
                .map(AccountResponse::from);
    }

    @Transactional(readOnly = true)
    public OpeningReportResponse openingReport(LocalDate from, LocalDate to, String branchCode, int topPerBranch) {
        if (from != null && to != null && to.isBefore(from)) {
            throw BusinessException.invalid("periodTo cannot be earlier than periodFrom");
        }
        String branchFilter = (branchCode == null || branchCode.isBlank()) ? null : branchCode.trim();
        if (branchFilter != null && !branchRepository.existsById(branchFilter)) {
            throw BusinessException.notFound("Branch " + branchFilter + " is not registered");
        }
        int limit = Math.min(Math.max(topPerBranch, 1), maxTopPerBranch );
        LocalDate start = from == null ? EARLIEST : from;
        LocalDate end = to == null ? LATEST : to;

        List<SavingsAccountRepository.AccountRow> rows = repository.findLatestPerBranch(start, end, limit);

        Map<String, List<AccountItem>> accountsByBranch = rows.stream()
                .collect(Collectors.groupingBy(
                        SavingsAccountRepository.AccountRow::getBranchCode,
                        Collectors.mapping(this::toItem, Collectors.toList())));

        List<SavingsAccountRepository.BranchOpening> summaries = repository.summarizeOpenings(start, end);

        long totalOpened = summaries.stream()
                .mapToLong(SavingsAccountRepository.BranchOpening::getOpenedCount)
                .sum();

        BigDecimal totalDeposit = summaries.stream()
                .map(SavingsAccountRepository.BranchOpening::getTotalInitialDeposit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<BranchOpening> branches = new ArrayList<>();
        int rank = 1;
        for (SavingsAccountRepository.BranchOpening row : summaries) {
            int position = rank++;
            if (branchFilter != null && !branchFilter.equals(row.getBranchCode())) {
                continue;
            }
            branches.add(BranchOpening.builder()
                    .rank(position)
                    .branchCode(row.getBranchCode())
                    .branchName(row.getBranchName())
                    .city(row.getCity())
                    .openedCount(row.getOpenedCount())
                    .regularCount(row.getRegularCount())
                    .payrollCount(row.getPayrollCount())
                    .businessCount(row.getBusinessCount())
                    .totalInitialDeposit(MoneyUtil.scale(row.getTotalInitialDeposit()))
                    .averageInitialDeposit(MoneyUtil.scale(row.getAverageInitialDeposit()))
                    .share(MoneyUtil.shareOf(row.getOpenedCount(), totalOpened))
                    .accounts(accountsByBranch.getOrDefault(row.getBranchCode(), List.of()))
                    .build());
        }

        return OpeningReportResponse.builder()
                .periodFrom(from)
                .periodTo(to)
                .totalOpened(totalOpened)
                .totalInitialDeposit(MoneyUtil.scale(totalDeposit))
                .branches(branches)
                .build();
    }

    private AccountItem toItem(SavingsAccountRepository.AccountRow row) {
        return AccountItem.builder()
                .rankInBranch(row.getRankInBranch())
                .accountNumber(row.getAccountNumber())
                .customerName(row.getCustomerName())
                .savingsType(row.getSavingsType())
                .initialDeposit(MoneyUtil.scale(row.getInitialDeposit()))
                .openedAt(row.getOpenedAt())
                .build();
    }
}