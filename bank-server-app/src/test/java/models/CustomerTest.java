package models;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Customer Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CustomerTest {

    @Test
    @Order(3)
    @DisplayName("Constructor should set fields correctly")
    void testConstructorSetsFields() {
        Customer c = new Customer("001", "Rahul");

        assertEquals("001", c.getCustomerId());
        assertEquals("Rahul", c.getName());
    }

    @Test
    @Order(2)
    @DisplayName("Null values in constructor should throw IllegalArgumentException")
    void testConstructorNullValues() {
        assertThrows(IllegalArgumentException.class, () -> new Customer(null, "Ram"));
        assertThrows(IllegalArgumentException.class, () -> new Customer("C005", null));
    }

    @Test
    @Order(1)
    @DisplayName("Customer")
    void testImmutability() {
        Customer c = new Customer("007", "Vinay");

        assertEquals("007", c.getCustomerId());
        assertEquals("Vinay", c.getName());
    }
}