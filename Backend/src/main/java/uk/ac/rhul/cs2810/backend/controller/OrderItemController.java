package uk.ac.rhul.cs2810.backend.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.model.MenuItem;
import uk.ac.rhul.cs2810.backend.model.OrderItem;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;
import uk.ac.rhul.cs2810.backend.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.backend.repository.OrderItemRepository;

/**
 * REST controller for managing order items.
 */
@RestController
@RequestMapping("/order_item")
@CrossOrigin(origins = "*")
public class OrderItemController {

  private final OrderItemRepository orderItemRepository;
  private final MenuItemRepository menuItemRepository;
  private final CustomerOrderRepository orderRepository;

  /**
   * Creates an OrderItemController with the relevant repositories.
   *
   * @param orderItemRepository repo used to access order items
   * @param menuItemRepository repo used to access menu items
   * @param orderRepository repo used to access customer orders
   */
  public OrderItemController(OrderItemRepository orderItemRepository,
      MenuItemRepository menuItemRepository, CustomerOrderRepository orderRepository) {
    this.orderItemRepository = orderItemRepository;
    this.menuItemRepository = menuItemRepository;
    this.orderRepository = orderRepository;
  }

  /**
   * Returns all order items belonging to a specific order.
   *
   * @param orderId the order id
   * @return the list of order items for that order
   */
  @GetMapping("/byOrder/{orderId}")
  public ResponseEntity<List<OrderItem>> getOrderItemsByOrder(@PathVariable Long orderId) {
    return ResponseEntity.ok(orderItemRepository.findByOrderId(orderId));
  }

  /**
   * Creates a new order item for an existing order.
   *
   * @param params contains serialized parameters
   * @return the created order item
   */
  @PostMapping("/create")
  @Transactional
  public ResponseEntity<OrderItem> createOrderItem(@RequestBody Map<String, String> params) {

    MenuItem menuItem = menuItemRepository
        .findById(Long.parseLong(params.get("menu_id"))).orElseThrow();

    CustomerOrder order = orderRepository
        .findById(Long.parseLong(params.get("order_id"))).orElseThrow();

    OrderItem item = new OrderItem();
    item.setItem(menuItem);
    item.setQuantity(Integer.parseInt(params.get("quantity")));
    item.setRequest(params.getOrDefault("request", ""));
    item.setOrder(order);

    item = orderItemRepository.save(item);
    recalculateTotal(order);

    return ResponseEntity.ok(item);
  }

  /**
   * Updates the quantity of an order item.
   * If the quantity is zero or less, the item is deleted instead.
   *
   * @param params contains serialized parameters
   * @return the updated order item, or no content if deleted
   */
  @PostMapping("/updateQuantity")
  @Transactional
  public ResponseEntity<OrderItem> updateQuantity(@RequestBody Map<String, String> params) {

    OrderItem item = orderItemRepository
        .findById(Long.parseLong(params.get("order_item_id"))).orElseThrow();

    int quantity = Integer.parseInt(params.get("quantity"));

    if (quantity <= 0) {
      CustomerOrder order = item.getOrder();
      orderItemRepository.delete(item);
      recalculateTotal(order);
      return ResponseEntity.noContent().build();
    }

    item.setQuantity(quantity);
    item = orderItemRepository.save(item);

    recalculateTotal(item.getOrder());
    return ResponseEntity.ok(item);
  }

  /**
   * Deletes an order item.
   *
   * @param params contains serialized parameters
   * @return no content after deletion
   */
  @PostMapping("/delete")
  @Transactional
  public ResponseEntity<Void> deleteOrderItem(@RequestBody Map<String, String> params) {

    OrderItem item = orderItemRepository
        .findById(Long.parseLong(params.get("order_item_id"))).orElseThrow();

    CustomerOrder order = item.getOrder();
    orderItemRepository.delete(item);

    recalculateTotal(order);
    return ResponseEntity.noContent().build();
  }

  /**
   * Recalculates and saves the total for an order.
   *
   * @param order the order to recalculate
   */
  private void recalculateTotal(CustomerOrder order) {
    List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());

    BigDecimal total = new BigDecimal(0);
    for (OrderItem item : items) {
      total = total.add(BigDecimal.valueOf((item.getQuantity()))
        .multiply(item.getItem().getPrice()));
    }

    order.setTotal(total);
    orderRepository.save(order);
  }
}