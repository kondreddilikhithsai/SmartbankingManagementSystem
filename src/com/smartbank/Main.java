package com.smartbank;

import com.smartbank.model.*;
import com.smartbank.service.BankService;
import java.math.BigDecimal;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        BankService bank = new BankService();
        Scanner sc = new Scanner(System.in);

        // Sample Seed Data (Customer ID 1001 - Siva)
        bank.createCustomer(new Customer(1001, "Siva", "9876543210", "Hyderabad"), "siva", "1234");
        bank.openAccount("ACC101", 1001, AccountType.SAVINGS, new BigDecimal("5000.00"));

        while (true) {
            System.out.println("\n=== SMART BANKING SYSTEM ===");
            System.out.println("1. Login\n2. Exit");
            System.out.print("Choose: ");
            int choice = Integer.parseInt(sc.nextLine());
            if (choice == 2) break;

            System.out.print("Username (admin / siva): ");
            String user = sc.nextLine();
            System.out.print("Password (admin123 / 1234): ");
            String pass = sc.nextLine();

            try {
                User loggedIn = bank.login(user, pass);
                if (loggedIn.role() == Role.ADMIN) {
                    adminMenu(bank, sc);
                } else {
                    customerMenu(bank, sc, loggedIn.customerId());
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        sc.close();
    }

    private static void adminMenu(BankService bank, Scanner sc) throws InterruptedException {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. Create Customer\n2. View All Customers\n3. Open Account\n4. View All Accounts");
            System.out.println("5. Block Account\n6. Bank Reports (Streams)\n7. Run Multithreading Demo\n8. Logout");
            System.out.print("Choose: ");
            int ch = Integer.parseInt(sc.nextLine());
            if (ch == 8) break;

            try {
                switch (ch) {
                    case 1 -> {
                        System.out.print("Customer ID: "); int id = Integer.parseInt(sc.nextLine());
                        System.out.print("Name: "); String name = sc.nextLine();
                        System.out.print("Phone: "); String phone = sc.nextLine();
                        System.out.print("Address: "); String addr = sc.nextLine();
                        System.out.print("Login Username: "); String u = sc.nextLine();
                        System.out.print("Login Password: "); String p = sc.nextLine();
                        bank.createCustomer(new Customer(id, name, phone, addr), u, p);
                        System.out.println("Customer created!");
                    }
                    case 2 -> bank.getAllCustomers().forEach(System.out::println);
                    case 3 -> {
                        System.out.print("Account No: "); String acc = sc.nextLine();
                        System.out.print("Customer ID: "); int cid = Integer.parseInt(sc.nextLine());
                        System.out.print("Type (SAVINGS/CURRENT/SALARY): ");
                        AccountType type = AccountType.valueOf(sc.nextLine().toUpperCase());
                        System.out.print("Opening Balance: ");
                        BigDecimal bal = new BigDecimal(sc.nextLine());
                        bank.openAccount(acc, cid, type, bal);
                        System.out.println("Account opened!");
                    }
                    case 4 -> bank.getAllAccounts().forEach(a ->
                        System.out.println(a.getAccountNumber() + " | " + a.getType() + " | Bal: " + a.getBalance() + " | " + a.getStatus()));
                    case 5 -> {
                        System.out.print("Account No to block: ");
                        bank.blockAccount(sc.nextLine());
                        System.out.println("Account blocked.");
                    }
                    case 6 -> {
                        System.out.println("Total Bank Liquidity: " + bank.getTotalBankBalance());
                        System.out.println("Accounts >= 1000:");
                        bank.getAccountsAboveBalance(new BigDecimal("1000"))
                            .forEach(a -> System.out.println(a.getAccountNumber() + " -> " + a.getBalance()));
                    }
                    case 7 -> {
                        System.out.print("Account No for concurrency test: ");
                        String accNo = sc.nextLine();
                        bank.simulateConcurrentTransactions(accNo);
                        System.out.println("Done! Updated Balance: " + bank.getAccount(accNo).getBalance());
                    }
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private static void customerMenu(BankService bank, Scanner sc, int customerId) {
        while (true) {
            System.out.println("\n--- CUSTOMER MENU (ID: " + customerId + ") ---");
            System.out.println("1. Deposit\n2. Withdraw\n3. Transfer\n4. Check Balance\n5. Transaction History\n6. Logout");
            System.out.print("Choose: ");
            int ch = Integer.parseInt(sc.nextLine());
            if (ch == 6) break;

            try {
                switch (ch) {
                    case 1 -> {
                        System.out.print("Account No: "); String acc = sc.nextLine();
                        System.out.print("Amount: "); BigDecimal amt = new BigDecimal(sc.nextLine());
                        bank.getAccount(acc).deposit(amt, "Cash Deposit");
                        System.out.println("Deposited! New Balance: " + bank.getAccount(acc).getBalance());
                    }
                    case 2 -> {
                        System.out.print("Account No: "); String acc = sc.nextLine();
                        System.out.print("Amount: "); BigDecimal amt = new BigDecimal(sc.nextLine());
                        bank.getAccount(acc).withdraw(amt, "Cash Withdrawal");
                        System.out.println("Withdrawn! New Balance: " + bank.getAccount(acc).getBalance());
                    }
                    case 3 -> {
                        System.out.print("From Account: "); String from = sc.nextLine();
                        System.out.print("To Account: "); String to = sc.nextLine();
                        System.out.print("Amount: "); BigDecimal amt = new BigDecimal(sc.nextLine());
                        bank.transfer(from, to, amt);
                        System.out.println("Transfer successful!");
                    }
                    case 4 -> {
                        System.out.print("Account No: "); String acc = sc.nextLine();
                        System.out.println("Balance: " + bank.getAccount(acc).getBalance());
                    }
                    case 5 -> {
                        System.out.print("Account No: "); String acc = sc.nextLine();
                        System.out.println("Date | Type | Amount | Balance | Status");
                        bank.getAccount(acc).getHistory().forEach(t ->
                            System.out.printf("%s | %s | %s | %s | %s%n",
                                t.timestamp(), t.type(), t.amount(), t.balanceAfter(), t.status()));
                    }
                }
            } catch (Exception e) {
                System.out.println("Transaction failed: " + e.getMessage());
            }
        }
    }
}
