package uk.ac.rhul.cs2810.backend.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

public class TableTest {

  @Test
  void GetterSetterTest(){

    Waiter waiter = new Waiter(42L, "Manny", "Hertz", "Her92", "her92@email.net");
    CustomerOrder order = new CustomerOrder();
    order.setId(1L);
    Table table = new Table();
    Table table2 = new Table();

    table.setId(5L);
    assertEquals(5L, table.getId());
    table.setWaiter(waiter);
    assertEquals(waiter, table.getWaiter());
    table.addOrder(order);
    assertEquals(order.getId(), table.getOrder(order).getId());
    table.removeOrder(order);
    assertEquals(table.getOrders(), table2.getOrders());



  }

}
