package uk.ac.rhul.cs2810.backend.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

class OrderItemTest {

  @Test
  void constructorSetsItemAndQuantityDefaultsToZero() {
    MenuItem menuItem = mock(MenuItem.class);

    OrderItem orderItem = new OrderItem(menuItem);

    assertSame(menuItem, orderItem.getItem(), "Constructor should set the MenuItem");
    assertEquals(0, orderItem.getQuantity(), "Default quantity should be 0");
    assertNull(orderItem.getId(), "ID should be null before persistence assigns it");
  }

  @Test
  void setItemReplacesItem() {
    MenuItem original = mock(MenuItem.class);
    MenuItem replacement = mock(MenuItem.class);

    OrderItem orderItem = new OrderItem(original);
    orderItem.setItem(replacement);

    assertSame(replacement, orderItem.getItem(), "setItem should update the MenuItem reference");
  }

  @Test
  void setQuantityUpdatesQuantity() {
    OrderItem orderItem = new OrderItem(mock(MenuItem.class));

    orderItem.setQuantity(5);

    assertEquals(5, orderItem.getQuantity(), "Quantity should be updated to the set value");
  }

  @Test
  void setIdUpdatesId() {
    OrderItem orderItem = new OrderItem(mock(MenuItem.class));

    orderItem.setId(42L);

    assertEquals(42L, orderItem.getId(), "ID should be updated to the set value");
  }
}
