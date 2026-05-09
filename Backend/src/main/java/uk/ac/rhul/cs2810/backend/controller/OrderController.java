package uk.ac.rhul.cs2810.backend.controller;

import static uk.ac.rhul.cs2810.backend.model.Status.ACKNOWLEDGED;
import static uk.ac.rhul.cs2810.backend.model.Status.CANCELED;
import static uk.ac.rhul.cs2810.backend.model.Status.CLOSED;
import static uk.ac.rhul.cs2810.backend.model.Status.CONFIRMED;
import static uk.ac.rhul.cs2810.backend.model.Status.DELIVERED;
import static uk.ac.rhul.cs2810.backend.model.Status.PENDING;
import static uk.ac.rhul.cs2810.backend.model.Status.PREPARED;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.model.OrderItem;
import uk.ac.rhul.cs2810.backend.model.Status;
import uk.ac.rhul.cs2810.backend.model.Waiter;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;
import uk.ac.rhul.cs2810.backend.repository.TableRepository;
import uk.ac.rhul.cs2810.backend.repository.WaiterRepository;

/**
 * REST controller for customer order operations.
 */
@RestController
@CrossOrigin(origins = "*")
public class OrderController {

  private final CustomerOrderRepository orderRepository;
  private final WaiterRepository waiterRepository;
  private final TableRepository tableRepository;

  /**
   * Constructor for dependency injection.
   *
   * @param waiterRepository repository used to access waiters
   * @param orderRepository repository used to access customer orders
   * @param tableRepository repository used to access tables
   */
  @Autowired
  public OrderController(WaiterRepository waiterRepository,
      CustomerOrderRepository orderRepository,
      TableRepository tableRepository) {
    this.orderRepository = orderRepository;
    this.waiterRepository = waiterRepository;
    this.tableRepository = tableRepository;
  }

  /**
   * Creates a new customer order; order status is set to pending by default.
   *
   * @param body request body containing paid, total, and table_id
   * @return the created order
   */
  @PostMapping("/orders/create")
  public ResponseEntity<CustomerOrder> createOrder(@RequestBody Map<String, String> body) {
    CustomerOrder order = new CustomerOrder();

    order.setPaid(Boolean.parseBoolean(body.getOrDefault("paid", "false")));
    order.setTotal(new BigDecimal(body.getOrDefault("total", "0")));
    order.setStatus(PENDING);

    String tableIdStr = body.get("table_id");
    if (tableIdStr != null) {
      tableRepository.findById(Long.parseLong(tableIdStr))
          .ifPresent(order::setTable);
    }

    order = orderRepository.save(order);
    return ResponseEntity.ok(order);
  }

  /**
   * Finds a waiter and order via id.
   * Sets order as confirmed.
   * Assigns that waiter to the order.
   * Saves and returns.
   *
   * @param params request parameters containing order and waiter ids
   * @return the updated order
   */
  @PostMapping(value = "/orders/confirmOrder")
  public ResponseEntity<CustomerOrder> confirmOrder(@RequestBody Map<String, String> params) {

    Waiter waiter = waiterRepository
        .findById(Long.valueOf(params.get("waiter_id"))).orElse(null);

    CustomerOrder order = orderRepository
        .findById(Long.valueOf(params.get("order_id"))).orElseThrow();

    if (waiter != null) {
      order.setWaiter(waiter);
    }
    order.setWaiterConfirmed(Status.valueOf(params.get("status_confirmed")));

    return ResponseEntity.ok(orderRepository.save(order));
  }

  /**
   * Cancels an order from the waiter side.
   *
   * @param params request parameters containing the order id
   * @return the updated order
   */
  @PostMapping(value = "/orders/cancelOrder")
  public ResponseEntity<CustomerOrder> cancelOrder(@RequestBody Map<String, String> params) {

    CustomerOrder order = orderRepository
        .findById(Long.valueOf(params.get("order_id"))).orElseThrow();

    order.setWaiterCanceled(Status.valueOf(params.get("status_canceled")));

    return ResponseEntity.ok(orderRepository.save(order));
  }

  /**
   * Kitchen accepts an order and starts preparing it.
   *
   * @param params request parameters containing the order id
   * @return the updated order
   */
  @PostMapping(value = "/orders/kitchen/accept")
  public ResponseEntity<CustomerOrder> kitchenAcceptOrder(
      @RequestBody Map<String, String> params) {

    CustomerOrder order = orderRepository
        .findById(Long.valueOf(params.get("order_id"))).orElseThrow();

    order.setKitchenConfirmed(Status.valueOf(params.get("status_acknowledged")));

    return ResponseEntity.ok(orderRepository.save(order));
  }

  /**
   * Kitchen rejects/cancels an order.
   *
   * @param params request parameters containing the order id
   * @return the updated order
   */
  @PostMapping(value = "/orders/kitchen/reject")
  public ResponseEntity<CustomerOrder> kitchenRejectOrder(
      @RequestBody Map<String, String> params) {

    CustomerOrder order = orderRepository
        .findById(Long.valueOf(params.get("order_id"))).orElseThrow();

    order.setKitchenRejected(Status.valueOf(params.get("status_canceled")));

    return ResponseEntity.ok(orderRepository.save(order));
  }

  /**
   * Checks repository for order_id in param body.
   * Sets status as delivered if status_delivered = DELIVERED.
   *
   * @param params request parameters containing the order id
   * @return HTTP OK with the updated order
   */
  @PostMapping(value = "/orders/kitchen/ready")
  public ResponseEntity<CustomerOrder> kitchenReadyOrder(
      @RequestBody Map<String, String> params) {

    CustomerOrder order = orderRepository
        .findById(Long.valueOf(params.get("order_id"))).orElseThrow();

    order.setPrepared(Status.valueOf(params.get("status_prepared")));

    return ResponseEntity.ok(orderRepository.save(order));
  }

  /**
   * Marks an order as delivered.
   *
   * @param params request parameters containing the order id
   * @return the updated order
   */
  @PostMapping(value = "/orders/confirmDelivery")
  public ResponseEntity<CustomerOrder> confirmDelivery(@RequestBody Map<String, String> params) {

    CustomerOrder order = orderRepository
        .findById(Long.valueOf(params.get("order_id"))).orElseThrow();

    order.setDelivered(Status.valueOf(params.get("status_delivered")));

    return ResponseEntity.ok(orderRepository.save(order));
  }

  /**
   * Marks an order as paid.
   *
   * @param params request parameters containing the order id
   * @return the updated order
   */
  @PostMapping(value = "/orders/markPaid")
  public ResponseEntity<CustomerOrder> markPaid(@RequestBody Map<String, String> params) {

    CustomerOrder order = orderRepository
        .findById(Long.valueOf(params.get("order_id"))).orElseThrow();

    order.setPaid(true);

    return ResponseEntity.ok(orderRepository.save(order));
  }

  /**
   * Marks an order as unpaid.
   *
   * @param params request parameters containing the order id
   * @return the updated order
   */
  @PostMapping(value = "/orders/markUnpaid")
  public ResponseEntity<CustomerOrder> markUnpaid(@RequestBody Map<String, String> params) {

    CustomerOrder order = orderRepository
        .findById(Long.valueOf(params.get("order_id"))).orElseThrow();

    order.setPaid(false);

    return ResponseEntity.ok(orderRepository.save(order));
  }

  /**
   * Returns unpaid pay-later orders for the waiter payments column.
   *
   * @return matching orders
   */
  @GetMapping("/orders/payments")
  public ResponseEntity<List<CustomerOrder>> getPaymentOrders() {
    List<CustomerOrder> result = new ArrayList<>();

    List<CustomerOrder> deliveredOrders = orderRepository.findByStatus(DELIVERED);
    List<CustomerOrder> closedOrders = orderRepository.findByStatus(CLOSED);

    for (CustomerOrder order : deliveredOrders) {
      if (!order.isPaid()) {
        result.add(order);
      }
    }

    for (CustomerOrder order : closedOrders) {
      if (!order.isPaid()) {
        result.add(order);
      }
    }

    return ResponseEntity.ok(result);
  }

  /**
   * Returns all orders with the requested status.
   *
   * @param status the status to filter by
   * @return matching orders
   */
  @GetMapping("/orders/byStatus")
  public ResponseEntity<List<CustomerOrder>> getOrdersByStatus(@RequestParam Status status) {
    return ResponseEntity.ok(orderRepository.findByStatus(status));
  }

  /**
   * Returns current orders for the waiter view.
   *
   * @return current orders
   */
  @GetMapping("/orders/current")
  public ResponseEntity<List<CustomerOrder>> getCurrentOrders() {
    List<CustomerOrder> orders = new ArrayList<>();
    orders.addAll(orderRepository.findByStatus(CONFIRMED));
    orders.addAll(orderRepository.findByStatus(ACKNOWLEDGED));
    orders.addAll(orderRepository.findByStatus(PREPARED));
    return ResponseEntity.ok(orders);
  }

  /**
   * Returns previous orders for the waiter view.
   *
   * @return previous orders
   */
  @GetMapping("/orders/previous")
  public ResponseEntity<List<CustomerOrder>> getPreviousOrders() {
    List<CustomerOrder> orders = new ArrayList<>();
    orders.addAll(orderRepository.findByStatus(DELIVERED));
    orders.addAll(orderRepository.findByStatus(CANCELED));
    orders.addAll(orderRepository.findByStatus(CLOSED));
    return ResponseEntity.ok(orders);
  }

  /**
   * Returns incoming kitchen orders.
   * These are waiter-confirmed but not yet accepted by kitchen.
   *
   * @return kitchen incoming orders
   */
  @GetMapping("/orders/kitchen/incoming")
  public ResponseEntity<List<CustomerOrder>> getKitchenIncomingOrders() {
    return ResponseEntity.ok(orderRepository.findByStatus(CONFIRMED));
  }

  /**
   * Returns kitchen preparing orders.
   *
   * @return kitchen preparing orders
   */
  @GetMapping("/orders/kitchen/preparing")
  public ResponseEntity<List<CustomerOrder>> getKitchenPreparingOrders() {
    return ResponseEntity.ok(orderRepository.findByStatus(ACKNOWLEDGED));
  }

  /**
   * Returns kitchen previous orders.
   * Rejected/canceled orders should appear here.
   *
   * @return kitchen previous orders
   */
  @GetMapping("/orders/kitchen/previous")
  public ResponseEntity<List<CustomerOrder>> getKitchenPreviousOrders() {
    List<CustomerOrder> orders = new ArrayList<>();
    orders.addAll(orderRepository.findByStatus(CANCELED));
    orders.addAll(orderRepository.findByStatus(DELIVERED));
    return ResponseEntity.ok(orders);
  }

  /**
   * Returns the time an order was placed.
   *
   * @param params request parameters containing the order id
   * @return the placed time
   */
  @PostMapping(value = "/orders/returnTimePlaced")
  public ResponseEntity<LocalDateTime> returnTimePlaced(@RequestBody Map<String, String> params) {

    CustomerOrder order = orderRepository
        .findById(Long.valueOf(params.get("order_id"))).orElseThrow();

    return ResponseEntity.ok(order.getTimePlaced());
  }

  /**
   * Returns the time an order was delivered.
   *
   * @param params request parameters containing the order id
   * @return the delivered time, or no content if not delivered
   */
  @PostMapping(value = "/orders/returnTimeDelivered")
  public ResponseEntity<LocalDateTime> returnTimeDelivered(
      @RequestBody Map<String, String> params) {

    CustomerOrder order = orderRepository
        .findById(Long.valueOf(params.get("order_id"))).orElseThrow();

    if (order.getTimeDelivered() == null) {
      return ResponseEntity.noContent().build();
    }

    return ResponseEntity.ok(order.getTimeDelivered());
  }

  /**
   * Returns kitchen timing details for a single order.
   *
   * @param id the order id
   * @return kitchen timing summary
   */
  @GetMapping("/orders/kitchen/times/{id}")
  public ResponseEntity<Map<String, Object>> getKitchenTimes(@PathVariable Long id) {
    CustomerOrder order = orderRepository.findById(id).orElseThrow();

    Map<String, Object> result = new LinkedHashMap<>();
    result.put("orderId", order.getId());
    result.put("status", order.getStatus());
    result.put("timePlaced", order.getTimePlaced());
    result.put("timeAcknowledged", order.getTimeAcknowledged());
    result.put("timePrepared", order.getTimePrepared());
    result.put("timeDelivered", order.getTimeDelivered());

    Long waitToKitchenSeconds = null;
    Long kitchenPrepSeconds = null;
    Long totalLifecycleSeconds = null;

    if (order.getTimePlaced() != null && order.getTimeAcknowledged() != null) {
      waitToKitchenSeconds = Duration.between(
          order.getTimePlaced(), order.getTimeAcknowledged()).getSeconds();
    }

    if (order.getTimeAcknowledged() != null && order.getTimePrepared() != null) {
      kitchenPrepSeconds = Duration.between(
          order.getTimeAcknowledged(), order.getTimePrepared()).getSeconds();
    }

    if (order.getTimePlaced() != null && order.getTimeDelivered() != null) {
      totalLifecycleSeconds = Duration.between(
          order.getTimePlaced(), order.getTimeDelivered()).getSeconds();
    }

    result.put("waitToKitchenSeconds", waitToKitchenSeconds);
    result.put("kitchenPrepSeconds", kitchenPrepSeconds);
    result.put("totalLifecycleSeconds", totalLifecycleSeconds);

    return ResponseEntity.ok(result);
  }

  /**
   * Returns all orders for a specific table.
   *
   * @param tableId the table id
   * @return list of orders for that table
   */
  @GetMapping("/orders/byTable/{tableId}")
  public ResponseEntity<List<CustomerOrder>> getOrdersByTable(@PathVariable Long tableId) {
    List<CustomerOrder> all = new ArrayList<>();
    all.addAll(orderRepository.findByStatus(PENDING));
    all.addAll(orderRepository.findByStatus(CONFIRMED));
    all.addAll(orderRepository.findByStatus(ACKNOWLEDGED));
    all.addAll(orderRepository.findByStatus(PREPARED));
    all.addAll(orderRepository.findByStatus(DELIVERED));
    all.addAll(orderRepository.findByStatus(CANCELED));
    all.addAll(orderRepository.findByStatus(CLOSED));

    List<CustomerOrder> filtered = new ArrayList<>();
    for (CustomerOrder order : all) {
      if (order.getTable() != null && order.getTable().getId().equals(tableId)) {
        filtered.add(order);
      }
    }
    return ResponseEntity.ok(filtered);
  }

  /**
   * Returns a single order by its id.
   *
   * @param id the order id
   * @return the order, or 404 if not found
   */
  @GetMapping("/orders/{id}")
  public ResponseEntity<CustomerOrder> getOrderById(@PathVariable Long id) {
    return orderRepository.findById(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }
}