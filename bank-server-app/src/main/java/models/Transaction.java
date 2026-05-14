
package models;

import java.util.Date;

public class Transaction {

    private String transactionId;

    private TransactionType type;

    private double amount;

    private Date timestamp;

    private String sourceAccountId;

    private String targetAccountId;

    private double balanceAfter;

    public Transaction(String transactionId, TransactionType type, double amount,
                       String sourceAccountId, String targetAccountId,
                       double balanceAfter) {
        this.transactionId = transactionId;

        this.type = type;

        this.amount = amount;

        this.timestamp = new Date();

        this.sourceAccountId = sourceAccountId;

        this.targetAccountId = targetAccountId;

        this.balanceAfter = balanceAfter;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public String getSourceAccountId() {
        return sourceAccountId;
    }

    public String getTargetAccountId() {
        return targetAccountId;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

}


