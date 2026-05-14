package service;

import exceptions.InsufficientFundsException;
import exceptions.InvalidAccountException;
import exceptions.NegativeOrZeroAmountException;
import models.Transaction;
import models.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.BankRepository;
import repository.BankRepositoryImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServiceIntegrationTest {

    private BankRepository repo;
    private BankServiceImpl service;

    @BeforeEach
    void setUp() {

        repo = new BankRepositoryImpl();
        service = new BankServiceImpl(repo);
        service.init();
    }

    // Deposit → Balance → Last 10 transactions

    @Test
    void deposit_updatesBalance_andAppearsInLast10() {

        assertEquals(500.0, service.getBalance("100001"));

        double after = service.deposit("100001", 200.0);
        assertEquals(700.0, after);
        assertEquals(700.0, service.getBalance("100001"));

        List<Transaction> last10 = service.getLast10Transactions("100001");
        assertEquals(1, last10.size());

        Transaction t = last10.get(0);
        assertEquals(TransactionType.DEPOSIT, t.getType());
        assertEquals(200.0, t.getAmount());
        assertEquals(700.0, t.getBalanceAfter());
        // In your deposit() code: sourceAccountId = accId, targetAccountId = null
        assertEquals("100001", t.getSourceAccountId());
        assertNull(t.getTargetAccountId());
    }

    // Withdraw → Last 10 → Balance (and no negative balances ever)
    @Test
    void withdraw_updatesBalance_andAppearsInLast10() {

        assertEquals(500.0, service.getBalance("100002"));

        double after = service.withdraw("100002", 100.0);
        assertEquals(400.0, after);
        assertEquals(400.0, service.getBalance("100002"));

        List<Transaction> last10 = service.getLast10Transactions("100002");
        assertEquals(1, last10.size());

        Transaction t = last10.get(0);
        assertEquals(TransactionType.WITHDRAWAL, t.getType());
        assertEquals(100.0, t.getAmount());
        assertEquals(400.0, t.getBalanceAfter());
        assertEquals("100002", t.getSourceAccountId());
        assertNull(t.getTargetAccountId());

        // Overdraw should throw and keep state unchanged
        assertThrows(InsufficientFundsException.class, () -> service.withdraw("100002", 10_000.0));
        assertEquals(400.0, service.getBalance("100002"));
        assertEquals(1, service.getLast10Transactions("100002").size());
    }

// Transfer → Both balances → Last 10 (both accounts)

    @Test
    void transfer_updatesBothBalances_andLogsOnBothSides() {
        assertEquals(500.0, service.getBalance("100003"));
        assertEquals(500.0, service.getBalance("100004"));

        service.transfer("100003", "100004", 300.0);

        assertEquals(200.0, service.getBalance("100003"));
        assertEquals(800.0, service.getBalance("100004"));

        List<Transaction> srcLast = service.getLast10Transactions("100003");
        List<Transaction> dstLast = service.getLast10Transactions("100004");

        assertEquals(1, srcLast.size());
        assertEquals(1, dstLast.size());

        Transaction out = srcLast.get(0);
        assertEquals(TransactionType.TRANSFER_OUT, out.getType());
        assertEquals(300.0, out.getAmount());
        assertEquals("100003", out.getSourceAccountId());
        assertEquals("100004", out.getTargetAccountId());
        assertEquals(200.0, out.getBalanceAfter());

        Transaction in = dstLast.get(0);
        assertEquals(TransactionType.TRANSFER_IN, in.getType());
        assertEquals(300.0, in.getAmount());
        assertEquals("100003", in.getSourceAccountId());
        assertEquals("100004", in.getTargetAccountId());
        assertEquals(800.0, in.getBalanceAfter());
    }


// Invalid account → uniform error everywhere

    @Test
    void invalidAccount_throwsEverywhere() {
        assertThrows(InvalidAccountException.class, () -> service.getBalance("NO_ACC"));
        assertThrows(InvalidAccountException.class, () -> service.deposit("NO_ACC", 10.0));
        assertThrows(InvalidAccountException.class, () -> service.withdraw("NO_ACC", 10.0));
        assertThrows(InvalidAccountException.class, () -> service.getLast10Transactions("NO_ACC"));

        assertThrows(InvalidAccountException.class, () -> service.transfer("NOPE", "100001", 10.0));
        assertThrows(InvalidAccountException.class, () -> service.transfer("100001", "NOPE", 10.0));
    }

// Last 10 boundary: more than 10 transactions returns only last 10

    @Test
    void last10_returnsOnlyMostRecent10() {
        // Make 12 deposits of 1.0 (simple numbers for exact equality)
        for (int i = 0; i < 12; i++) {
            service.deposit("100008", 1.0);
        }
        assertEquals(512.0, service.getBalance("100008"));

        List<Transaction> last10 = service.getLast10Transactions("100008");
        assertEquals(10, last10.size());
        // last entry must be the 12th deposit result (512.0)
        assertEquals(512.0, last10.get(9).getBalanceAfter());
    }


// Insufficient funds protection for transfer

    @Test
    void transfer_insufficientFunds_rejectedAndNoTxnAdded() {
        assertEquals(500.0, service.getBalance("100009"));
        assertEquals(500.0, service.getBalance("100010"));

        assertThrows(InsufficientFundsException.class, () -> service.transfer("100009", "100010", 10_000.0));

        // Balances unchanged
        assertEquals(500.0, service.getBalance("100009"));
        assertEquals(500.0, service.getBalance("100010"));

        // No transactions added
        assertTrue(service.getLast10Transactions("100009").isEmpty());
        assertTrue(service.getLast10Transactions("100010").isEmpty());
    }

// Amount validation: zero / negative rejected across ops
    @Test
    void amountValidation_zeroOrNegative_rejected() {
        assertThrows(NegativeOrZeroAmountException.class, () -> service.deposit("100005", 0.0));
        assertThrows(NegativeOrZeroAmountException.class, () -> service.deposit("100005", -1.0));

        assertThrows(NegativeOrZeroAmountException.class, () -> service.withdraw("100005", 0.0));
        assertThrows(NegativeOrZeroAmountException.class, () -> service.withdraw("100005", -1.0));

        assertThrows(NegativeOrZeroAmountException.class, () -> service.transfer("100005", "100006", 0.0));
        assertThrows(NegativeOrZeroAmountException.class, () -> service.transfer("100005", "100006", -1.0));
    }

// Self-transfer rejected

    @Test
    void selfTransfer_rejected() {
        assertThrows(IllegalArgumentException.class, () -> service.transfer("100007", "100007", 10.0));
    }



}