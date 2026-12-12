package com.novaliza.savings.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "branch")
@Getter
@Setter
public class Branch {

    @Id
    @Column(name = "branch_code", length = 4)
    private String branchCode;

    @Column(name = "branch_name", nullable = false, length = 60)
    private String branchName;

    @Column(nullable = false, length = 40)
    private String city;
}