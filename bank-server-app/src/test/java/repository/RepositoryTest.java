package repository;

import models.Account;
import models.Customer;
import models.Transaction;
import models.TransactionType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.*;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {

    @Mock
    private Map<String, Account> mockAccountStore;

    private BankRepositoryImpl repo;

    private Account acc101;
    private Account acc102;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        repo = new BankRepositoryImpl();

        // Accounts with digit IDs
        acc101 = new Account("101", new Customer("C101", "John"), 5000);
        acc102 = new Account("102", new Customer("C102", "Alice"), 3000);

        // manually insert into repo store because repo uses internal map
        repo.saveAccount(acc101);
        repo.saveAccount(acc102);
    }


    @Test
    void testGetAccountById_shouldReturnCorrectAccount() {
        Account result = repo.getAccountById("101");
        assertNotNull(result);
        assertEquals("101", result.getAccountId());
    }

    @Test
    void testGetAccountById_shouldReturnNullForMissingAccount() {
        Account result = repo.getAccountById("999");
        assertNull(result);
    }


    @Test
    void testGetAllAccounts_shouldReturnAllAccounts() {
        List<Account> result = repo.getAllAccounts();

        assertEquals(2, result.size());
        assertTrue(result.contains(acc101));
        assertTrue(result.contains(acc102));
    }


    @Test
    void testAppendTransaction_shouldAddTransactionToAccount() {
        Transaction t = new Transaction(
                "T1",
                TransactionType.DEPOSIT,
                1000,
                "101",
                null,
                6000
        );

        repo.appendTransaction("101", t);

        assertEquals(1, acc101.getTxnCount());
    }

    @Test
    void testAppendTransaction_shouldNotAddIfAccountDoesNotExist() {
        Transaction t = new Transaction("T2", TransactionType.WITHDRAWAL,
                200, "999", null, 4800);

        repo.appendTransaction("999", t);

        // account 999 does not exist → should NOT throw, just ignore
        assertEquals(2, repo.getAllAccounts().size());
    }


    @Test
    void testGetTransactions_shouldReturnAccountTransactions() {
        Transaction t1 = new Transaction("T3", TransactionType.DEPOSIT, 500, "101", null, 5500);
        Transaction t2 = new Transaction("T4", TransactionType.DEPOSIT, 300, "101", null, 5800);

        repo.appendTransaction("101", t1);
        repo.appendTransaction("101", t2);

        List<Transaction> txns = repo.getTransactions("101");

        assertEquals(2, txns.size());
        assertSame(t1, txns.get(0));
        assertSame(t2, txns.get(1));
    }

    @Test
    void testGetTransactions_shouldReturnEmptyListForMissingAccount() {
        List<Transaction> txns = repo.getTransactions("888");

        assertNotNull(txns);
        assertTrue(txns.isEmpty());
    }


    @Test
    void testSeed_shouldAddMultipleAccounts() {
        Account a1 = new Account("201", new Customer("C201", "Mike"), 1500);
        Account a2 = new Account("202", new Customer("C202", "Sara"), 2500);

        List<Account> accList = Arrays.asList(a1, a2);

        repo.seed(accList);

        assertEquals(4, repo.getAllAccounts().size());
        assertNotNull(repo.getAccountById("201"));
        assertNotNull(repo.getAccountById("202"));
    }
}