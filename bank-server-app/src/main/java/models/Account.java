package models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Account {
    private final String accountId;
    private final Customer customer;
    private double balance;

    private final List<Transaction> transactions = new ArrayList<>();

    public Account(String accountId, Customer customer, double balance) {
        if (accountId == null || customer == null) {
            throw new IllegalArgumentException("AccountId and Customer cannot be null");
        }
        this.accountId = accountId;
        this.customer = customer;
        this.balance = balance;

    }

    public void addTransaction(Transaction txn) {
        if (txn == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }
        transactions.add(txn);
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public int getTxnCount() {
        return transactions.size();
    }

    public String getAccountId() {
        return accountId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}