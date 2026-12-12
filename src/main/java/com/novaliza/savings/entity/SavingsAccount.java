package com.novaliza.savings.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.hibernate.annotations.CreationTimestamp;


@Entity
@Table(name = "savings_account")
@Setter
@Getter
public class SavingsAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, unique = true, length = 10)
    private String accountNumber;

    @Column(name = "customer_name", nullable = false, length = 80)
    private String customerName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_code", nullable = false)
    private Branch branch;

    @Enumerated(EnumType.STRING)
    @Column(name = "savings_type", nullable = false, length = 20)
    private SavingsType savingsType;

    @Column(name = "initial_deposit", nullable = false, precision = 19, scale = 2)
    private BigDecimal initialDeposit = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(name = "opened_at", nullable = false)
    private LocalDate openedAt;

    @Column(nullable = false)
    private boolean active = true;

}