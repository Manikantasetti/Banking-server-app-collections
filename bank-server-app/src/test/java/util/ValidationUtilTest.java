package util;

import exceptions.DuplicateCustomerAccountException;
import exceptions.InsufficientFundsException;
import exceptions.NegativeOrZeroAmountException;
import models.Account;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
public class ValidationUtilTest {
    @Test
    void shouldThrowExceptionWhenAmountIsZero() {
        assertThrows(NegativeOrZeroAmountException.class, () -> {
            ValidationUtil.checkPositiveAmount(0);
        });
    }

    @Test
    void shouldThrowInvalidAccountExceptionWhenAccountIdIsNull() {
        assertThrows(RuntimeException.class, () -> {
            ValidationUtil.validateAccountId(null);
        });
    }

    @Test
    void shouldThrowInsufficientFundsException() {
        assertThrows(RuntimeException.class, () -> {
            ValidationUtil.checkSufficientFunds(100, 200);
        });
    }



}
