package com.smartbank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import com.smartbank.exception.AccountBlockedException;
import com.smartbank.exception.InsufficientBalanceException;
import com.smartbank.exception.InvalidAmountException;

public abstract class Account {
    private final String accountNumber;
    private final int customerId;
    private final AccountType type;
    private BigDecimal balance;
    private AccountStatus status = AccountStatus.ACTIVE;
    private final List<Transaction> history = new ArrayList<>();

    protected Account(String accountNumber, int customerId, AccountType type, BigDecimal openingBalance) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.type = type;
        this.balance = openingBalance;
    }

    public synchronized void deposit(BigDecimal amount, String note) {
        validateActive();
        validatePositive(amount);
        balance = balance.add(amount);
        record(TransactionType.DEPOSIT, amount, "SUCCESS", note);
    }

    public synchronized void withdraw(BigDecimal amount, String note) {
        validateActive();
        validatePositive(amount);
        if (!canWithdraw(amount)) {
            record(TransactionType.WITHDRAW, amount, "FAILED", "Insufficient funds");
            throw new InsufficientBalanceException("Insufficient balance in account " + accountNumber);
        }
        balance = balance.subtract(amount);
        record(TransactionType.WITHDRAW, amount, "SUCCESS", note);
    }

    protected abstract boolean canWithdraw(BigDecimal amount);

    protected void validateActive() {
        if (status != AccountStatus.ACTIVE) {
            throw new AccountBlockedException("Account " + accountNumber + " is " + status);
        }
    }

    protected void validatePositive(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero");
        }
    }

    protected void record(TransactionType type, BigDecimal amount, String statusStr, String note) {
        history.add(new Transaction(
            UUID.randomUUID().toString().substring(0, 8),
            LocalDateTime.now(),
            type,
            amount,
            balance,
            statusStr,
            note
        ));
    }

    public synchronized BigDecimal getBalance() { return balance; }
    public String getAccountNumber() { return accountNumber; }
    public int getCustomerId() { return customerId; }
    public AccountType getType() { return type; }
    public AccountStatus getStatus() { return status; }
    public void setStatus(AccountStatus status) { this.status = status; }
    public synchronized List<Transaction> getHistory() { return Collections.unmodifiableList(history); }
}
