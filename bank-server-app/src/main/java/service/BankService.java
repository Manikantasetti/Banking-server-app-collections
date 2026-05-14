package service;

import models.Transaction;
import java.util.List;
public interface BankService {

    double getBalance(String accountId);

    double deposit(String accountId, double amount);

    double withdraw(String accountId, double amount);

    void transfer(String sourceAccountId, String targetAccountId, double amount);

    List<Transaction> getLast10Transactions(String accountId);

    void init();

}
