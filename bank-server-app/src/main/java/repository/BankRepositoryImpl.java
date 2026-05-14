package repository;

import models.Account;
import models.Transaction;

import java.util.*;

public class BankRepositoryImpl implements BankRepository {

    private final Map<String, Account> accounts = new HashMap<>();

    @Override
    public Account getAccountById(String accountId) {
        return accounts.get(accountId);
    }

    @Override
    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    @Override
    public void appendTransaction(String accountId, Transaction txn) {
        Account acc = accounts.get(accountId);
        if (acc != null) {
            acc.addTransaction(txn);
        }
    }

    @Override
    public List<Transaction> getTransactions(String accountId) {
        Account acc = accounts.get(accountId);
        return (acc != null) ? acc.getTransactions() : Collections.emptyList();
    }

    @Override
    public void saveAccount(Account account) {
        accounts.put(account.getAccountId(), account);
    }

    @Override
    public void seed(List<Account> accList) {
        for (Account acc : accList) {
            saveAccount(acc);
        }
    }
}