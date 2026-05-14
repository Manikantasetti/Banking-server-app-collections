package util;

import exceptions.*;

public class ValidationUtil {

    public static void checkPositiveAmount(double amount) {
        if (amount <= 0) {
            throw new NegativeOrZeroAmountException("Amount must be greater than zero");
        }
    }

    /** accountId must be non-null, non-empty, and digits only */
    public static void validateAccountId(String accountId) {
        if (accountId == null || accountId.isBlank() || !accountId.matches("\\d+")) {
            throw new InvalidAccountException("Invalid account id (digits only)");
        }
    }

    public static void checkSufficientFunds(double balance, double amount) {
        if (balance < amount) {
            throw new InsufficientFundsException("Insufficient funds");
        }
    }
}