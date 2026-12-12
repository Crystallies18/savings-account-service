package com.novaliza.savings.controller;

import com.novaliza.savings.dto.AccountResponse;
import com.novaliza.savings.dto.OpenAccountRequest;
import com.novaliza.savings.dto.OpeningReportResponse;
import com.novaliza.savings.service.SavingsAccountService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/accounts")
public class SavingsAccountController {

    private final SavingsAccountService service;

    public SavingsAccountController(SavingsAccountService service) {
        this.service = service;
    }

    @PostMapping("/create/v1")
    public ResponseEntity<AccountResponse> open(@Valid @RequestBody OpenAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.openAccount(request));
    }

    @GetMapping("/search-account")
    public Page<AccountResponse> search(
            @RequestParam(required = false) String name,
            @PageableDefault(size = 10, sort = "openedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.searchAccounts(name, pageable);
    }

    @GetMapping("/opening-report")
    public OpeningReportResponse openingReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String branchCode,
            @RequestParam(defaultValue = "5") int latestPerBranch) {
        return service.openingReport(from, to, branchCode, latestPerBranch);
    }
}