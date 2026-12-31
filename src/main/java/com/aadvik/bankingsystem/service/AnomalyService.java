package com.aadvik.bankingsystem.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.aadvik.bankingsystem.entity.BankTransaction;
import com.aadvik.bankingsystem.ml.IsolationForest;

@Service
public class AnomalyService {

    private static final int MIN_TRANSACTIONS = 10;
    private static final double THRESHOLD = 0.78;

    private final AccountService accountService;

    public AnomalyService(AccountService accountService) {
        this.accountService = accountService;
    }

    public record SuspiciousTransaction(BankTransaction transaction, double score) {
    }

    public List<SuspiciousTransaction> findSuspicious(Long accountId) {
        List<BankTransaction> history = accountService.getHistory(accountId);
        List<SuspiciousTransaction> suspicious = new ArrayList<>();
        if (history.size() < MIN_TRANSACTIONS) {
            return suspicious;
        }

        List<double[]> data = new ArrayList<>();
        for (BankTransaction transaction : history) {
            data.add(toRow(transaction));
        }

        IsolationForest forest = new IsolationForest(data);
        for (BankTransaction transaction : history) {
            double score = forest.score(toRow(transaction));
            if (score > THRESHOLD) {
                suspicious.add(new SuspiciousTransaction(transaction, score));
            }
        }
        return suspicious;
    }

    // The model only looks at the amount
    private double[] toRow(BankTransaction transaction) {
        return new double[] { transaction.getAmount().doubleValue() };
    }
}