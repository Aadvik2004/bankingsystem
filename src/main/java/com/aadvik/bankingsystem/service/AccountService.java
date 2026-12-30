package com.aadvik.bankingsystem.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aadvik.bankingsystem.entity.Account;
import com.aadvik.bankingsystem.exception.AccountNotFoundException;
import com.aadvik.bankingsystem.repository.AccountRepository;

@Service
public class AccountService {

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    public Account create(Account account) {
        return repository.save(account);
    }

    public List<Account> getAll() {
        return repository.findAll();
    }

    public Account getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + id));
    }

    @Transactional
    public Account deposit(Long id, BigDecimal amount) {
        checkAmount(amount);
        Account account = getById(id);
        account.setBalance(account.getBalance().add(amount));
        return repository.save(account);
    }

    @Transactional
    public Account withdraw(Long id, BigDecimal amount) {
        checkAmount(amount);
        Account account = getById(id);
        checkBalance(account, amount);
        account.setBalance(account.getBalance().subtract(amount));
        return repository.save(account);
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        checkAmount(amount);
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        Account sender = getById(fromId);
        Account receiver = getById(toId);
        checkBalance(sender, amount);

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));
        repository.save(sender);
        repository.save(receiver);
    }

    private void checkAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    private void checkBalance(Account account, BigDecimal amount) {
        if (amount.compareTo(account.getBalance()) > 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
    }
}