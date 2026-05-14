package presentation;

import models.Transaction;
import repository.BankRepositoryImpl;
import service.BankService;
import service.BankServiceImpl;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class BankingApp {

    public static void main(String[] args) {
        BankRepositoryImpl repo = new BankRepositoryImpl();
        BankService service = new BankServiceImpl(repo);

        service.init();

        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                printMenu();
                int ch = readMenuChoice(sc);

                try {
                    switch (ch) {
                        case 1: { // Balance
                            String accId = prompt(sc, "Account ID: ");
                            double balance = service.getBalance(accId);
                            System.out.println("Balance = " + balance);
                            break;
                        }
                        case 2: { // Deposit
                            String accId = prompt(sc, "Account ID: ");
                            // validate existence
                            service.getBalance(accId);
                            double amount = readPositiveDouble(sc, "Amount: ");
                            double newBal = service.deposit(accId, amount);
                            System.out.println("New balance = " + newBal);
                            break;
                        }
                        case 3: { // Withdraw
                            String accId = prompt(sc, "Account ID: ");
                            service.getBalance(accId);
                            double amount = readPositiveDouble(sc, "Amount: ");
                            double newBal = service.withdraw(accId, amount);
                            System.out.println("New balance = " + newBal);
                            break;
                        }
                        case 4: { // Transfer
                            String src = prompt(sc, "Source: ");
                            double srcBefore = service.getBalance(src);

                            String dst = prompt(sc, "Destination: ");
                            double dstBefore = service.getBalance(dst);

                            double amount = readPositiveDouble(sc, "Amount: ");

                            try {
                                service.transfer(src, dst, amount);
                                System.out.println("Transfer completed");

                                // Fetch updated balances
                                double srcAfter = service.getBalance(src);
                                double dstAfter = service.getBalance(dst);

                                // Print both before/after
                                System.out.printf("Source (%s) balance: before=%.2f, after=%.2f%n", src, srcBefore, srcAfter);
                                System.out.printf("Destination (%s) balance: before=%.2f, after=%.2f%n", dst, dstBefore, dstAfter);

                            } catch (IllegalArgumentException | IllegalStateException e) {
                                // in case your service throws on invalid accounts or insufficient funds
                                System.out.println("Transfer failed: " + e.getMessage());
                            }
                            break;
                        }
                        case 5: { // Last 10 Transactions
                            String accId = prompt(sc, "Account ID: ");
                            List<Transaction> last10 = service.getLast10Transactions(accId);
                            if (last10.isEmpty()) {
                                System.out.println("(No transactions)");
                            } else {
                                for (Transaction txn : last10) {
                                    System.out.println(
                                            txn.getTransactionId() + " | " +
                                                    txn.getType() + " | " +
                                                    txn.getAmount() + " | " +
                                                    "postBal=" + txn.getBalanceAfter() + " | " +
                                                    txn.getTimestamp()
                                    );
                                }
                            }
                            break;
                        }
                        case 6: { // Exit
                            System.out.println("THANK YOU FOR USING OUR BANKING APP.");
                            System.exit(0);
                            break;
                        }
                        default:
                            System.out.println("Invalid choice. Try again.");
                    }
                } catch (Exception e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- Banking Menu ---");
        System.out.println("1. Balance");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Transfer");
        System.out.println("5. Last 10 Transactions");
        System.out.println("6. Exit");
        System.out.print("Choose: ");
    }

    private static String prompt(Scanner sc, String message) {
        System.out.print(message);
        return sc.next().trim();
    }

    private static int readMenuChoice(Scanner sc) {
        while (true) {
            try {
                return Integer.parseInt(sc.next().trim());
            } catch (NumberFormatException ex) {
                System.out.print("Please enter a number between 1 and 6: ");
            }
        }
    }

    private static double readPositiveDouble(Scanner sc, String prompt) {
        System.out.print(prompt);
        while (true) {
            try {
                String token = sc.next().trim();
                double val = Double.parseDouble(token);
                if (val > 0) return val;
                System.out.print("Amount must be > 0. Try again: ");
            } catch (NumberFormatException | InputMismatchException ex) {
                System.out.print("Invalid number. Try again: ");
            }
        }
    }
}