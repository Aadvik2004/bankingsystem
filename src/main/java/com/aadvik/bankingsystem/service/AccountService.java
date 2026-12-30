package com.aadvik.bankingsystem.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aadvik.bankingsystem.entity.Account;
import com.aadvik.bankingsystem.entity.BankTransaction;
import com.aadvik.bankingsystem.entity.TransactionType;
import com.aadvik.bankingsystem.exception.AccountNotFoundException;
import com.aadvik.bankingsystem.repository.AccountRepository;
import com.aadvik.bankingsystem.repository.BankTransactionRepository;

@Service
public class AccountService {

    private final AccountRepository repository;
    private final BankTransactionRepository transactionRepository;

    public AccountService(AccountRepository repository, BankTransactionRepository transactionRepository) {
        this.repository = repository;
        this.transactionRepository = transactionRepository;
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

    public List<BankTransaction> getHistory(Long id) {
        getById(id);
        return transactionRepository.findByAccountIdOrderByIdDesc(id);
    }

    @Transactional
    public Account deposit(Long id, BigDecimal amount) {
        checkAmount(amount);
        Account account = getById(id);
        account.setBalance(account.getBalance().add(amount));
        Account saved = repository.save(account);
        record(saved, TransactionType.DEPOSIT, amount);
        return saved;
    }

    @Transactional
    public Account withdraw(Long id, BigDecimal amount) {
        checkAmount(amount);
        Account account = getById(id);
        checkBalance(account, amount);
        account.setBalance(account.getBalance().subtract(amount));
        Account saved = repository.save(account);
        record(saved, TransactionType.WITHDRAW, amount);
        return saved;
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
        record(sender, TransactionType.TRANSFER_OUT, amount);
        record(receiver, TransactionType.TRANSFER_IN, amount);
    }

    private void record(Account account, TransactionType type, BigDecimal amount) {
        transactionRepository.save(
                new BankTransaction(account.getId(), type, amount, account.getBalance()));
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