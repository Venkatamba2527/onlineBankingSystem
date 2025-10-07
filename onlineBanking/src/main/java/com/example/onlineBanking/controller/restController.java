package com.example.onlinebanking.controller;

import com.example.onlineBanking.entity.Account;
import com.example.onlineBanking.service.accountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/accounts")
public class restController {
    @Autowired
    private accountService accountService;

    @GetMapping
    public List<Account> getAll() {
        return accountService.getAllAccounts();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Account> getById(@PathVariable Long id) {
        Optional<Account> account = accountService.getAccountById(id);
        return account.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public Account create(@RequestParam String accountNumber, @RequestParam String name, @RequestParam double initialBalance) {
        return accountService.createAccount(accountNumber, name, initialBalance);
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<String> deposit(@PathVariable Long id, @RequestParam double amount) {
        accountService.deposit(id, amount);
        return ResponseEntity.ok("Deposit successful");
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<String> withdraw(@PathVariable Long id, @RequestParam double amount) {
        accountService.withdraw(id, amount);
        return ResponseEntity.ok("Withdrawal successful");
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@RequestParam Long sourceId, @RequestParam Long targetId, @RequestParam double amount) {
        accountService.transfer(sourceId, targetId, amount);
        return ResponseEntity.ok("Transfer successful");
    }
}