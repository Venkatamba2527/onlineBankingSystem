package com.example.onlinebanking.controller;

import com.example.onlineBanking.entity.Account;
import com.example.onlineBanking.service.accountService;
import com.example.onlineBanking.service.accountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class webController {
    @Autowired
    private accountService accountService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("accounts", accountService.getAllAccounts());
        return "index";
    }

    @GetMapping("/accounts/{id}")
    public String accountDetails(@PathVariable Long id, Model model) {
        Account account = accountService.getAccountById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        model.addAttribute("account", account);
        return "account-details";
    }

    @GetMapping("/create-account")
    public String createAccountForm() {
        return "create-account";
    }

    @PostMapping("/create-account")
    public String createAccount(@RequestParam String accountNumber, @RequestParam String name, @RequestParam double initialBalance) {
        accountService.createAccount(accountNumber, name, initialBalance);
        return "redirect:/";
    }

    // Similar forms for deposit, withdraw, transfer can be added
}