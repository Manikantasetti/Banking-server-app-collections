package service;

import exceptions.InvalidAccountException;
import models.Transaction;
import models.Account;
import models.TransactionType;
import repository.BankRepository;
import util.SampleDataUtil;
import util.ValidationUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BankServiceImpl implements BankService{

    private final BankRepository repository;

    public BankServiceImpl(BankRepository repository) {
        this.repository = repository;
    }

    @Override
    public void init() {
        List<Account> accounts = SampleDataUtil.createSampleAccounts();
        repository.seed(accounts);
    }

    @Override
    public double getBalance(String accountId) {
        Account acc = findAccountOrThrow(accountId);
        return acc.getBalance();
    }


    @Override
    public double deposit(String accountId, double amount) {
        Account acc = findAccountOrThrow(accountId);
        ValidationUtil.checkPositiveAmount(amount);

        double newBalance = acc.getBalance() + amount;
        acc.setBalance(newBalance);//700

        Transaction txn = new Transaction(
                generateTxnId(),
                TransactionType.DEPOSIT,
                amount,
                acc.getAccountId(),
                null,
                newBalance
        );
        repository.appendTransaction(accountId, txn);
        return newBalance;
    }

    @Override
    public double withdraw(String accountId, double amount) {
        Account acc = findAccountOrThrow(accountId);
        ValidationUtil.checkPositiveAmount(amount);
        ValidationUtil.checkSufficientFunds(acc.getBalance(), amount);

        double newBalance = acc.getBalance() - amount;
        acc.setBalance(newBalance);

        Transaction txn = new Transaction(
                generateTxnId(),
                TransactionType.WITHDRAWAL,
                amount,
                acc.getAccountId(),
                null,
                newBalance
        );
        repository.appendTransaction(accountId, txn);
        return newBalance;
    }

    @Override
    public void transfer(String sourceAccountId, String targetAccountId, double amount) {
        if (sourceAccountId.equals(targetAccountId)) {
            throw new IllegalArgumentException("Source and destination cannot be same");
        }
        Account src = findAccountOrThrow(sourceAccountId);
        Account dst = findAccountOrThrow(targetAccountId);

        ValidationUtil.checkPositiveAmount(amount);
        ValidationUtil.checkSufficientFunds(src.getBalance(), amount);

        // debit source
        double srcNew = src.getBalance() - amount;
        src.setBalance(srcNew);
        Transaction outTxn = new Transaction(
                generateTxnId(),
                TransactionType.TRANSFER_OUT,
                amount,
                src.getAccountId(),
                dst.getAccountId(),
                srcNew
        );
        repository.appendTransaction(src.getAccountId(), outTxn);

        // credit destination
        double dstNew = dst.getBalance() + amount;
        dst.setBalance(dstNew);
        Transaction inTxn = new Transaction(
                generateTxnId(),
                TransactionType.TRANSFER_IN,
                amount,
                src.getAccountId(),
                dst.getAccountId(),
                dstNew
        );
        repository.appendTransaction(dst.getAccountId(), inTxn);
    }

    @Override
    public List<Transaction> getLast10Transactions(String accountId) {
        Account acc = findAccountOrThrow(accountId); // validates
        List<Transaction> all = repository.getTransactions(acc.getAccountId());//15
        int n = all.size();//15
        if (n <= 10) return all;//FALSE
        return new ArrayList<>(all.subList(n - 10, n));//5,15
    }

    // Helpers
    private Account findAccountOrThrow(String accountId) {
        ValidationUtil.validateAccountId(accountId);
        Account acc = repository.getAccountById(accountId);//100001
        if (acc == null) {
            throw new InvalidAccountException("Account not found: " + accountId);
        }
        return acc;
    }

    private String generateTxnId() {
        return UUID.randomUUID().toString();
    }
}
