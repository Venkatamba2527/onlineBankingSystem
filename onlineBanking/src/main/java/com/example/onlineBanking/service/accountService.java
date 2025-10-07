package com.example.onlineBanking.service;

import com.example.onlineBanking.entity.Account;
import com.example.onlineBanking.entity.Transaction;
import com.example.onlineBanking.repository.accountRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class accountService {
    @Autowired
    private accountRepo accountRepository;

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Optional<Account> getAccountById(Long id) {
        return accountRepository.findById(id);
    }

    public Optional<Account> getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    @Transactional
    public Account createAccount(String accountNumber, String name, double initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        if (accountRepository.findByAccountNumber(accountNumber).isPresent()) {
            throw new IllegalArgumentException("Account number already exists.");
        }
        Account account = new Account();
        account.setAccountNumber(accountNumber);
        account.setAccountHolderName(name);
        account.setBalance(initialBalance);
        Account saved = accountRepository.save(account);
        addTransaction(saved, "Account created with initial balance: " + initialBalance, 0, initialBalance);
        return saved;
    }

    @Transactional
    public void deposit(Long accountId, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));
        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account);
        addTransaction(account, "Deposited: " + amount, amount, account.getBalance());
    }

    @Transactional
    public void withdraw(Long accountId, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));
        if (amount > account.getBalance()) {
            throw new IllegalArgumentException("Insufficient balance.");
        }
        account.setBalance(account.getBalance() - amount);
        accountRepository.save(account);
        addTransaction(account, "Withdrew: " + amount, -amount, account.getBalance());
    }

    @Transactional
    public void transfer(Long sourceId, Long targetId, double amount) {
        Account source = accountRepository.findById(sourceId)
                .orElseThrow(() -> new IllegalArgumentException("Source account not found."));
        Account target = accountRepository.findById(targetId)
                .orElseThrow(() -> new IllegalArgumentException("Target account not found."));
        withdraw(sourceId, amount);  // Reuse withdraw
        deposit(targetId, amount);
        addTransaction(source, "Transferred: " + amount + " to account " + target.getAccountNumber(), -amount, source.getBalance());
        addTransaction(target, "Received transfer: " + amount + " from account " + source.getAccountNumber(), amount, target.getBalance());
    }

    private void addTransaction(Account account, String details, double amount, double balanceAfter) {
        Transaction tx = new Transaction();
        tx.setDetails(details);
        tx.setAmount(amount);
        tx.setBalanceAfter(balanceAfter);
        tx.setAccount(account);
        account.getTransactions().add(tx);
        accountRepository.save(account);  // Save to persist transaction
    }
}