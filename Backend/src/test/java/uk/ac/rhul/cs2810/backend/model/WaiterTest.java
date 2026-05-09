package uk.ac.rhul.cs2810.backend.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class WaiterTest {

  @Test
  void GetterSetterTest(){
    Waiter waiter = new Waiter();
    waiter.setId(42L);
    waiter.setFirstName("Manny");
    waiter.setLastName("Hertz");
    waiter.setUsername("Her92");
    waiter.setEmail("her92@email.net");
    assertEquals(42, waiter.getId());
    assertEquals("Manny", waiter.getFirstName());
    assertEquals("Hertz", waiter.getLastName());
    assertEquals("Her92", waiter.getUsername());
    assertEquals("her92@email.net", waiter.getEmail());

  }

  @Test
  void assignOrdersTest(){
    Waiter waiter = new Waiter(42L, "Manny", "Hertz", "Her92", "her92@email.net");
    CustomerOrder customerOrder = new CustomerOrder();
    waiter.assignOrder(customerOrder);
    assertEquals(customerOrder, waiter.getAssignedOrders().get(0));
  }

  @Test
  void cancelOrderTest() {
    Waiter waiter = new Waiter(42L, "Manny", "Hertz", "Her92", "her92@email.net");
    CustomerOrder customerOrder = new CustomerOrder();
    waiter.assignOrder(customerOrder);
    waiter.cancelOrder(customerOrder);
    assertThrows(IndexOutOfBoundsException.class, () -> {

      waiter.getAssignedOrders().get(0);
    });

  }

  @Test
  void cancelMultiOrdersTest() {
    Waiter waiter = new Waiter(42L, "Manny", "Hertz", "Her92", "her92@email.net");
    CustomerOrder customerOrder = new CustomerOrder();
    CustomerOrder customerOrder1 = new CustomerOrder();
    CustomerOrder customerOrder2 = new CustomerOrder();
    CustomerOrder customerOrder3 = new CustomerOrder();
    waiter.assignOrder(customerOrder);
    waiter.assignOrder(customerOrder1);
    waiter.assignOrder(customerOrder2);
    waiter.assignOrder(customerOrder3);
    waiter.cancelOrder(customerOrder2);

    assertEquals(customerOrder3, waiter.getAssignedOrders().get(2));

  }

  @Test
  void cancelNoOrders() {
    assertThrows(IndexOutOfBoundsException.class, () -> {

      Waiter waiter = new Waiter(42L, "Manny", "Hertz", "Her92", "her92@email.net");
      CustomerOrder customerOrder = new CustomerOrder();
      waiter.cancelOrder(customerOrder);
    });
  }



}
