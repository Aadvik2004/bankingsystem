package com.aadvik.bankingsystem.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.aadvik.bankingsystem.entity.Account;
import com.aadvik.bankingsystem.entity.BankTransaction;
import com.aadvik.bankingsystem.service.AccountService;
import com.aadvik.bankingsystem.service.AnomalyService;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService service;
    private final AnomalyService anomalyService;

    public AccountController(AccountService service, AnomalyService anomalyService) {
        this.service = service;
        this.anomalyService = anomalyService;
    }

    @PostMapping
    public ResponseEntity<Account> create(@RequestBody Account account) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(account));
    }

    @GetMapping
    public List<Account> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Account getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping("/{id}/deposit")
    public Account deposit(@PathVariable Long id, @RequestParam BigDecimal amount) {
        return service.deposit(id, amount);
    }

    @PostMapping("/{id}/withdraw")
    public Account withdraw(@PathVariable Long id, @RequestParam BigDecimal amount) {
        return service.withdraw(id, amount);
    }

    @PostMapping("/transfer")
    public String transfer(@RequestParam Long fromId, @RequestParam Long toId, @RequestParam BigDecimal amount) {
        service.transfer(fromId, toId, amount);
        return "Transfer successful";
    }

    @GetMapping("/{id}/transactions")
    public List<BankTransaction> getHistory(@PathVariable Long id) {
        return service.getHistory(id);
    }

    @GetMapping("/{id}/suspicious")
    public List<AnomalyService.SuspiciousTransaction> getSuspicious(@PathVariable Long id) {
        return anomalyService.findSuspicious(id);
    }
}