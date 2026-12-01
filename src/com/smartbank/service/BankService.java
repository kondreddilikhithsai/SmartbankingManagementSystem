package com.smartbank.service;

import com.smartbank.exception.AccountNotFoundException;
import com.smartbank.model.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class BankService {
    private final Map<Integer, Customer> customers = new ConcurrentHashMap<>();
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();
    private final Map<String, User> users = new ConcurrentHashMap<>();

    public BankService() {
        // Default Admin Login
        users.put("admin", new User("admin", "admin123", Role.ADMIN, null));
    }

    public User login(String username, String password) {
        User user = users.get(username);
        if (user != null && user.password().equals(password)) {
            return user;
        }
        throw new IllegalArgumentException("Invalid username or password");
    }

    // Customer Management
    public void createCustomer(Customer c, String username, String password) {
        customers.put(c.id(), c);
        users.put(username, new User(username, password, Role.CUSTOMER, c.id()));
    }

    public void updateCustomer(int id, String name, String phone, String address) {
        if (!customers.containsKey(id)) throw new IllegalArgumentException("Customer not found: " + id);
        customers.put(id, new Customer(id, name, phone, address));
    }

    public void deleteCustomer(int id) {
        customers.remove(id);
    }

    public Customer getCustomer(int id) {
        return customers.get(id);
    }

    public Collection<Customer> getAllCustomers() {
        return customers.values();
    }

    // Account Management
    public Account openAccount(String accNo, int customerId, AccountType type, BigDecimal openingBalance) {
        if (!customers.containsKey(customerId)) {
            throw new IllegalArgumentException("Customer ID does not exist: " + customerId);
        }
        Account account = switch (type) {
            case SAVINGS -> new SavingsAccount(accNo, customerId, openingBalance);
            case CURRENT -> new CurrentAccount(accNo, customerId, openingBalance);
            case SALARY -> new SalaryAccount(accNo, customerId, openingBalance);
        };
        accounts.put(accNo, account);
        return account;
    }

    public void closeAccount(String accNo) {
        getAccount(accNo).setStatus(AccountStatus.CLOSED);
    }

    public void blockAccount(String accNo) {
        getAccount(accNo).setStatus(AccountStatus.BLOCKED);
    }

    public Account getAccount(String accNo) {
        Account acc = accounts.get(accNo);
        if (acc == null) throw new AccountNotFoundException("Account not found: " + accNo);
        return acc;
    }

    public Collection<Account> getAllAccounts() {
        return accounts.values();
    }

    // Fund Transfer (Deadlock-safe)
    public void transfer(String fromAccNo, String toAccNo, BigDecimal amount) {
        if (fromAccNo.equals(toAccNo)) throw new IllegalArgumentException("Cannot transfer to same account");
        Account first = getAccount(fromAccNo);
        Account second = getAccount(toAccNo);

        Account lock1 = first.getAccountNumber().compareTo(second.getAccountNumber()) < 0 ? first : second;
        Account lock2 = lock1 == first ? second : first;

        synchronized (lock1) {
            synchronized (lock2) {
                first.withdraw(amount, "Transfer to " + toAccNo);
                second.deposit(amount, "Transfer from " + fromAccNo);
            }
        }
    }

    // Reports using Java 8 Streams
    public List<Account> getAccountsAboveBalance(BigDecimal minBalance) {
        return accounts.values().stream()
            .filter(a -> a.getBalance().compareTo(minBalance) >= 0)
            .sorted(Comparator.comparing(Account::getBalance).reversed())
            .collect(Collectors.toList());
    }

    public BigDecimal getTotalBankBalance() {
        return accounts.values().stream()
            .map(Account::getBalance)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Multithreading Demo
    public void simulateConcurrentTransactions(String accNo) throws InterruptedException {
        Account acc = getAccount(accNo);
        try (ExecutorService pool = Executors.newFixedThreadPool(3)) {
            pool.submit(() -> acc.deposit(new BigDecimal("1000"), "Thread-1 Deposit"));
            pool.submit(() -> acc.deposit(new BigDecimal("2000"), "Thread-2 Deposit"));
            pool.submit(() -> {
                try {
                    acc.withdraw(new BigDecimal("500"), "Thread-3 Withdraw");
                } catch (Exception e) {
                    System.out.println("Thread-3 error: " + e.getMessage());
                }
            });
            pool.shutdown();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
