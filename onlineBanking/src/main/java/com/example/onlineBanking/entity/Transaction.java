package com.example.onlineBanking.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String details;
    private double amount;
    private double balanceAfter;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;
}