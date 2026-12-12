package com.novaliza.savings.service;

import com.novaliza.savings.dto.AccountResponse;
import com.novaliza.savings.dto.OpenAccountRequest;
import com.novaliza.savings.entity.Branch;
import com.novaliza.savings.entity.SavingsAccount;
import com.novaliza.savings.entity.SavingsType;
import com.novaliza.savings.exception.BusinessException;
import com.novaliza.savings.repository.BranchRepository;
import com.novaliza.savings.repository.SavingsAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SavingsAccountServiceTest {

    @Mock
    private SavingsAccountRepository repository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private SavingsAccountService service;

    private Branch branch;

    @BeforeEach
    void setUp() {
        branch = new Branch();
        branch.setBranchCode("0101");
        branch.setBranchName("Bintaro Sektor 7");
        branch.setCity("Tangerang Selatan");
    }

    private OpenAccountRequest request() {
        OpenAccountRequest request = new OpenAccountRequest();
        request.setAccountNumber("1000000011");
        request.setCustomerName("  Agus Salim  ");
        request.setBranchCode("0101");
        request.setSavingsType(SavingsType.REGULAR);
        request.setInitialDeposit(new BigDecimal("500000"));
        return request;
    }

    @Test
    @DisplayName("opens an account, trims the name and normalises the deposit")
    void opensAccount() {
        when(repository.existsByAccountNumber("1000000011")).thenReturn(false);
        when(branchRepository.findById("0101")).thenReturn(Optional.of(branch));
        when(repository.save(any(SavingsAccount.class))).thenAnswer(call -> {
            SavingsAccount saved = call.getArgument(0);
            saved.setOpenedAt(LocalDate.now());
            return saved;
        });

        AccountResponse response = service.openAccount(request());

        assertThat(response.getCustomerName()).isEqualTo("Agus Salim");
        assertThat(response.getInitialDeposit()).isEqualTo(new BigDecimal("500000.00"));
        assertThat(response.getBranchName()).isEqualTo("Bintaro Sektor 7");
        assertThat(response.isActive()).isTrue();
    }

    @Test
    @DisplayName("rejects an account number already exists")
    void rejectsDuplicateAccountNumber() {
        when(repository.existsByAccountNumber("1000000011")).thenReturn(true);

        assertThatThrownBy(() -> service.openAccount(request()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already exists");

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("rejects a branch that is not in the master")
    void rejectsUnknownBranch() {
        when(repository.existsByAccountNumber("1000000011")).thenReturn(false);
        when(branchRepository.findById("0101")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.openAccount(request()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("not registered");

        verify(repository, never()).save(any());
    }

}