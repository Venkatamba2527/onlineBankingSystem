package com.example.onlineBanking.repository;

import com.example.onlineBanking.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface transactionRepo extends JpaRepository<Transaction, Long> {
}