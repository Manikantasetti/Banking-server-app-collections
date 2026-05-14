package repository;

import models.Account;
import models.Transaction;

import java.util.List;

public interface BankRepository {
    Account getAccountById(String accountId);
    List<Account> getAllAccounts();
    void appendTransaction(String accountId, Transaction txn);
    List<Transaction> getTransactions(String accountId);
    void saveAccount(Account account);

    /** Convenience to bulk-seed accounts */
    void seed(List<Account> accounts);
}