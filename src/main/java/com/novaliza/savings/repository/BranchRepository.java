package com.novaliza.savings.repository;

import com.novaliza.savings.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BranchRepository extends JpaRepository<Branch, String> {
}