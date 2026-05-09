package uk.ac.rhul.cs2810.backend.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.ac.rhul.cs2810.backend.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;


@ExtendWith(MockitoExtension.class)
public class KitchenServiceTest {

  @Mock
  private MenuItemRepository menuItemRepository;

  @Mock
  private CustomerOrderRepository orderRepository;

  @InjectMocks
  private KitchenService kitchen;

  private MenuItem burger;
  private MenuItem fries;
  private CustomerOrder order1;
  private CustomerOrder order2;

  @BeforeEach
  void setUp() {
    burger = new MenuItem(1L, "Burger", "Beef burger with cheese", new BigDecimal("8.99"), List.of("Dairy"), "Main", 0, true, 0, 0.0);
    burger.setUnits(2);
    burger.setPreparingTime(0);

    fries = new MenuItem(2L, "Fries", "Crispy golden fries", new BigDecimal("3.49"), List.of("Vegan"), "Side", 0, true, 0, 0.0);
    fries.setUnits(7);
    fries.setPreparingTime(0);

    // rest unchanged
    OrderItem oi1 = new OrderItem(burger);
    oi1.setQuantity(2);
    OrderItem oi2 = new OrderItem(fries);
    oi2.setQuantity(2);
    OrderItem oi3 = new OrderItem(burger);
    oi3.setQuantity(3);

    order1 = new CustomerOrder();
    order1.addItems(List.of(oi1, oi2));

    order2 = new CustomerOrder();
    order2.addItems(List.of(oi3));

    lenient().when(menuItemRepository.findById(1L)).thenReturn(Optional.of(burger));
    lenient().when(menuItemRepository.findById(2L)).thenReturn(Optional.of(fries));
    lenient().when(orderRepository.findByStatus(Status.CONFIRMED)).thenReturn(new ArrayList<>());
  }

  @Test
  public void confirmOrderItemNotExist() {
    MenuItem fake = new MenuItem(99L, "Fake", "Does not exist", new BigDecimal("1.0"), List.of("Test"), "Test", 10, true, 20, 0.0);
    OrderItem fakeItem = new OrderItem(fake);
    CustomerOrder fakeOrder = new CustomerOrder();
    fakeOrder.addItems(List.of(fakeItem));
    // should fail as there is no such OrderItem
    assertFalse(kitchen.confirmOrder(fakeOrder));
  }

  @Test
  public void confirmOrderRepositoryExceptionTest() {
    when(menuItemRepository.findById(1L)).thenThrow(new RuntimeException("Database error"));
    assertFalse(kitchen.confirmOrder(order1));
  }

  @Test
  public void confirmOrderTest() {
    assertTrue(kitchen.confirmOrder(order1)); // stock sufficient
    assertFalse(kitchen.confirmOrder(order2)); // stock insufficient
    // (order is for 3 burger's but only 2 available)
  }

  @Test
  public void orderReadyNoOrdersTest() {
    // No order passed
    assertTrue(kitchen.getPendingOrders().isEmpty());
  }

  @Test
  public void orderReadyTest() {
    // confirm first
    kitchen.confirmOrder(order1);

    // prepare order
    kitchen.orderReady(order1);

    // Stock updates
    assertTrue(burger.getUnits() == 0);
    assertTrue(fries.getUnits() == 5);

    // Pending orders should still be empty
    assertTrue(kitchen.getPendingOrders().isEmpty());
  }

  @Test
  public void getPendingOrdersTest() {
    assertTrue(kitchen.getPendingOrders().isEmpty());

    kitchen.confirmOrder(order1);
    // pending orders are returned via mocked orderRepository
    when(orderRepository.findByStatus(Status.CONFIRMED)).thenReturn(List.of(order1));

    assertTrue(kitchen.getPendingOrders().size() == 1);
  }
}