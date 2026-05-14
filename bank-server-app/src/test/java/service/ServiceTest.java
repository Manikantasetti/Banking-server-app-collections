package service;

import exceptions.InsufficientFundsException;
import exceptions.InvalidAccountException;
import exceptions.NegativeOrZeroAmountException;
import models.Account;
import models.Customer;
import models.Transaction;
import models.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import repository.BankRepository;
import util.ValidationUtil;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ServiceTest {

    private BankRepository repo;
    private BankServiceImpl service;

    @BeforeEach
    void setup() {
        repo = Mockito.mock(BankRepository.class);
        service = new BankServiceImpl(repo);
    }

    // 1. GET BALANCE

    @Test
    @Order(2)
    void testGetBalanceSuccess() {
        Account acc = new Account("456", new Customer("C1", "User 1"), 500.0);
        when(repo.getAccountById("456")).thenReturn(acc);

        double bal = service.getBalance("456");

        assertEquals(500.0, bal);
        verify(repo).getAccountById("456");
    }

    @Test
    void getBalance_nullAccountId_throws() {
        assertThrows(InvalidAccountException.class, () -> service.getBalance(null));
    }


    @Test
    void getBalance_unknownAccount_throws() {

        when(repo.getAccountById("123")).thenReturn(null);

        assertThrows(InvalidAccountException.class, () -> service.getBalance("123"));
    }


    // 2. DEPOSIT

    @Test
    @Order(1)
    void testDepositSuccess() {
        Account acc = new Account("123", new Customer("C1", "User 1"), 500.0);
        when(repo.getAccountById("123")).thenReturn(acc);

        double newBal = service.deposit("123", 200.0);

        assertEquals(700.0, newBal);
        verify(repo).appendTransaction(eq("123"), any(Transaction.class));
    }

    @Test
    @Order(3)
    void testDepositNegativeAmount() {
        Account acc = new Account("123", new Customer("C1", "User 1"), 500.0);
        when(repo.getAccountById("123")).thenReturn(acc);

        assertThrows(NegativeOrZeroAmountException.class,
                () -> service.deposit("123", -50));
    }

    // 3. WITHDRAW

    @Test
    @Order(5)
    void testWithdrawSuccess() {
        Account acc = new Account("123", new Customer("C1", "User 1"), 500.0);
        when(repo.getAccountById("123")).thenReturn(acc);

        double newBal = service.withdraw("123", 100.0);
        assertEquals(400.0, newBal);

        verify(repo).appendTransaction(eq("123"), any(Transaction.class));
    }

    @Test
    @Order(4)
    void testWithdrawInsufficientFunds() {
        Account acc = new Account("123", new Customer("C1", "User 1"), 50.0);
        when(repo.getAccountById("123")).thenReturn(acc);

        assertThrows(InsufficientFundsException.class,
                () -> service.withdraw("123", 200.0));
    }

    // 4. TRANSFER

    @Test
    @Order(7)
    void testTransferSuccess() {
        Account src = new Account("123", new Customer("C1", "User 1"), 500.0);
        Account dst = new Account("456", new Customer("C2", "User 2"), 400.0);

        when(repo.getAccountById("123")).thenReturn(src);
        when(repo.getAccountById("456")).thenReturn(dst);

        service.transfer("123", "456", 100.0);

        assertEquals(400.0, src.getBalance());
        assertEquals(500.0, dst.getBalance());

        verify(repo).appendTransaction(eq("123"), any(Transaction.class));
        verify(repo).appendTransaction(eq("456"), any(Transaction.class));
    }

    @Test
    @Order(6)
    void testTransferSameAccount() {
        assertThrows(IllegalArgumentException.class,
                () -> service.transfer("123", "123", 50.0));
    }

    @Test
    @Order(8)
    void testTransferInvalidSource() {
        when(repo.getAccountById("123")).thenReturn(null);
        assertThrows(InvalidAccountException.class,
                () -> service.transfer("123", "456", 10.0));
    }

    // 5. LAST 10 TRANSACTIONS

    @Test
    @Order(9)
    void testGetLast10Transactions() {
        Account acc = new Account("123", new Customer("C1", "User"), 500.0);
        when(repo.getAccountById("123")).thenReturn(acc);

        // Create 12 transactions
        List<Transaction> list = Arrays.asList(
                new Transaction("T1", TransactionType.DEPOSIT, 10, "123", null, 510),
                new Transaction("T2", TransactionType.DEPOSIT, 20, "123", null, 530),
                new Transaction("T3", TransactionType.DEPOSIT, 30, "123", null, 560),
                new Transaction("T4", TransactionType.DEPOSIT, 40, "123", null, 600),
                new Transaction("T5", TransactionType.DEPOSIT, 50, "123", null, 650),
                new Transaction("T6", TransactionType.DEPOSIT, 60, "123", null, 710),
                new Transaction("T7", TransactionType.DEPOSIT, 70, "123", null, 780),
                new Transaction("T8", TransactionType.DEPOSIT, 80, "123", null, 860),
                new Transaction("T9", TransactionType.DEPOSIT, 90, "123", null, 950),
                new Transaction("T10", TransactionType.DEPOSIT, 100, "123", null, 1050),
                new Transaction("T11", TransactionType.DEPOSIT, 110, "123", null, 1160),
                new Transaction("T12", TransactionType.DEPOSIT, 120, "123", null, 1280)
        );

        when(repo.getTransactions("123")).thenReturn(list);

        List<Transaction> last10 = service.getLast10Transactions("123");

        assertEquals(10, last10.size());
        assertEquals("T3", last10.get(0).getTransactionId());
        assertEquals("T12", last10.get(9).getTransactionId());
    }
}