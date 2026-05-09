
package uk.ac.rhul.cs2810.backend.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uk.ac.rhul.cs2810.backend.model.Status.ACKNOWLEDGED;
import static uk.ac.rhul.cs2810.backend.model.Status.DELIVERED;
import static uk.ac.rhul.cs2810.backend.model.Status.CONFIRMED;
import static uk.ac.rhul.cs2810.backend.model.Status.ERROR;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

public class CustomerOrderTest
{

  @Test
  void GetterSetterTest(){
    Waiter waiter = new Waiter(42L, "Manny", "Hertz", "Her92", "her92@email.net");
    CustomerOrder customerOrder = new CustomerOrder();
    customerOrder.setId(1L);
    assertEquals(1, customerOrder.getId());


    customerOrder.setTotal(new BigDecimal(50));
    assertEquals(new BigDecimal(50), customerOrder.getTotal());

    customerOrder.setWaiter(waiter);
    assertEquals(waiter, customerOrder.getWaiter());

    LocalDateTime time = LocalDateTime.now();
    customerOrder.setTimeDelivered(time);

    assertEquals(time, customerOrder.getTimeDelivered());

    customerOrder.setKitchenConfirmed(ACKNOWLEDGED);
    assertTrue(customerOrder.isKitchenConfirmed());
    customerOrder.setWaiterConfirmed(CONFIRMED);
    assertTrue(customerOrder.isWaiterConfirmed());
    customerOrder.setDelivered(DELIVERED);
    assertTrue(customerOrder.isDelivered());
    customerOrder.setStatus(ERROR);
    assertEquals(ERROR, customerOrder.getStatus());

    customerOrder.setPaid(true);
    assertTrue(customerOrder.isPaid());

  }

}