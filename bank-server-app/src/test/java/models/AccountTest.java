package models;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AccountTest {

    @Test
    @DisplayName("Constructor should link customer.setAccount()")
    void testConstructor() {
        Customer customer = Mockito.mock(Customer.class);

        Account acc = new Account("123", customer, 1000);

        assertEquals("123", acc.getAccountId());
        assertEquals(1000, acc.getBalance());

    }

    @Test
    @DisplayName("Adding 1 transaction should increase count")
    void testAddSingleTransaction() {
        Customer customer = mock(Customer.class);
        Account acc = new Account("342", customer, 2000);

        Transaction txn = mock(Transaction.class);
        acc.addTransaction(txn);

        assertEquals(1, acc.getTxnCount());
        assertEquals(txn, acc.getTransactions().get(0));
    }

    @Test
    @DisplayName("Adding multiple transactions should store them")
    void testMultipleTransactions() {
        Customer customer = mock(Customer.class);
        Account acc = new Account("234", customer, 3000);

        Transaction t1 = mock(Transaction.class);
        Transaction t2 = mock(Transaction.class);

        acc.addTransaction(t1);
        acc.addTransaction(t2);

        List<Transaction> list = acc.getTransactions();

        assertEquals(2, acc.getTxnCount());
        assertSame(t1, list.get(0));
        assertSame(t2, list.get(1));
    }

    @Test
    @DisplayName("Null transaction must throw exception")
    void testNullTransaction() {
        Customer customer = mock(Customer.class);
        Account acc = new Account("345", customer, 4000);

        assertThrows(IllegalArgumentException.class,
                () -> acc.addTransaction(null));
    }
}
