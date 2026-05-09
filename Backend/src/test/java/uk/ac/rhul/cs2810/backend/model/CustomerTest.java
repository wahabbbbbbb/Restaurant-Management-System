package uk.ac.rhul.cs2810.backend.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Class to test Customer class.
 */
public class CustomerTest {


  @Test
  void gettersAndSettersTest() {
    // Test 1
    Customer customer = new Customer(0, 0, null, null, null);
    customer.setId(10);
    customer.setTableId(15);
    customer.setFirstName("Bob");
    customer.setLastName("Stuart");
    customer.setEmail("example@example.com");

    assertEquals(10, customer.getId());
    assertEquals(15, customer.getTableId());
    assertEquals("Bob", customer.getFirstName());
    assertEquals("Stuart", customer.getLastName());
    assertEquals("example@example.com", customer.getEmail());



  }


}
