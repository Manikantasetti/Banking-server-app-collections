package models;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Transaction Model Tests")
@TestMethodOrder(OrderAnnotation.class)
class TransactionTest {

    @Test
    @Order(2)
    @DisplayName("Constructor should set all fields correctly")
    void testConstructor() {
        Transaction t = new Transaction(
                "T001",
                TransactionType.DEPOSIT,
                500.0,
                "100",
                null,
                1500.0
        );

        assertEquals("T001", t.getTransactionId());
        assertEquals(TransactionType.DEPOSIT, t.getType());
        assertEquals(500.0, t.getAmount());
        assertEquals("100", t.getSourceAccountId());
        assertNull(t.getTargetAccountId());
        assertEquals(1500.0, t.getBalanceAfter());
        assertNotNull(t.getTimestamp()); // timestamp auto-created
    }

    @Test
    @Order(1)
    @DisplayName("Timestamp should be generated automatically")
    void testTimestampGenerated() {
        Transaction t = new Transaction(
                "T002",
                TransactionType.WITHDRAWAL,
                200.0,
                "200",
                null,
                800.0
        );

        Date ts = t.getTimestamp();

        assertNotNull(ts);
        assertTrue(ts.getTime() <= System.currentTimeMillis());
    }

    @Test
    @Order(4)
    @DisplayName("Mockito: mocking TransactionType usage")
    void testWithMockito() {
        TransactionType typeMock = mock(TransactionType.class);

        Transaction t = new Transaction(
                "T003",
                typeMock,
                300.0,
                "300",
                "400",
                1200.0
        );

        assertEquals(typeMock, t.getType());
    }

    @Test
    @Order(3)
    @DisplayName("Source and target account IDs should be returned properly")
    void testAccountIds() {
        Transaction t = new Transaction(
                "T004",
                TransactionType.TRANSFER_OUT,
                700.0,
                "500",
                "600",
                1300.0
        );

        assertEquals("500", t.getSourceAccountId());
        assertEquals("600", t.getTargetAccountId());
    }
}

