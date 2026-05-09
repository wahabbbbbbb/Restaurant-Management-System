package uk.ac.rhul.cs2810.backend.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.backend.model.Alert;
import uk.ac.rhul.cs2810.backend.model.AlertStatus;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.model.MenuItem;
import uk.ac.rhul.cs2810.backend.model.Status;
import uk.ac.rhul.cs2810.backend.model.Table;
import uk.ac.rhul.cs2810.backend.repository.AlertRepository;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;
import uk.ac.rhul.cs2810.backend.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.backend.repository.TableRepository;

/**
 * REST controller providing aggregated real-time data for the manager dashboard.
 */
@RestController
@RequestMapping("/manager")
@CrossOrigin(origins = "*")
public class ManagerController {



  private final TableRepository tableRepository;
  private final CustomerOrderRepository orderRepository;
  private final AlertRepository alertRepository;
  private final MenuItemRepository menuItemRepository;

  /**
   * Constructor for dependency injection.
   *
   * @param tableRepository repository used to access tables
   * @param orderRepository repository used to access customer orders
   * @param alertRepository repository used to access alerts
   * @param menuItemRepository repository used to access menu items
   */
  public ManagerController(
      TableRepository tableRepository,
      CustomerOrderRepository orderRepository,
      AlertRepository alertRepository,
      MenuItemRepository menuItemRepository) {

    this.tableRepository = tableRepository;
    this.orderRepository = orderRepository;
    this.alertRepository = alertRepository;
    this.menuItemRepository = menuItemRepository;
  }

  /**
   * Returns the current status of every table in the restaurant.
   *
   * @return list of table status summaries
   */
  @GetMapping("/tables")
  public ResponseEntity<List<Map<String, Object>>> getTableStatuses() {
    Iterable<Table> tables = tableRepository.findAll();
    List<CustomerOrder> activeOrders = getActiveOrders();
    List<Alert> urgentAlerts =
        alertRepository.findByStatus(AlertStatus.URGENT.name());

    List<Map<String, Object>> result = new ArrayList<>();

    for (Table table : tables) {
      Map<String, Object> entry = new LinkedHashMap<>();
      entry.put("tableId", table.getId());

      if (table.getWaiter() != null) {
        entry.put("waiterId", table.getWaiter().getId());
        entry.put(
            "waiterName",
            table.getWaiter().getFirstName() + " "
                + table.getWaiter().getLastName());
      } else {
        entry.put("waiterId", null);
        entry.put("waiterName", null);
      }

      List<Map<String, Object>> tableOrders = new ArrayList<>();
      for (CustomerOrder order : activeOrders) {
        if (order.getTable() != null
            && order.getTable().getId().equals(table.getId())) {
          tableOrders.add(toOrderSummary(order));
        }
      }
      entry.put("activeOrders", tableOrders);

      boolean hasAlert =
          urgentAlerts.stream()
              .anyMatch(
                  a -> table.getId().equals(a.getTableId()));
      entry.put("hasAlert", hasAlert);

      result.add(entry);
    }

    return ResponseEntity.ok(result);
  }

  /**
   * Returns the current order pipeline grouped by status.
   *
   * @return map of status group to list of order summaries
   */
  @GetMapping("/orders")
  public ResponseEntity<Map<String, Object>> getOrderPipeline() {
    Map<String, Object> pipeline = new LinkedHashMap<>();

    pipeline.put(
        "pending",
        toSummaryList(orderRepository.findByStatus(Status.PENDING)));
    pipeline.put(
        "confirmed",
        toSummaryList(orderRepository.findByStatus(Status.CONFIRMED)));
    pipeline.put(
        "inKitchen",
        toSummaryList(orderRepository.findByStatus(Status.ACKNOWLEDGED)));
    pipeline.put(
        "ready",
        toSummaryList(orderRepository.findByStatus(Status.PREPARED)));
    pipeline.put(
        "delivered",
        toSummaryList(orderRepository.findByStatus(Status.DELIVERED)));
    pipeline.put(
        "canceled",
        toSummaryList(orderRepository.findByStatus(Status.CANCELED)));
    pipeline.put("totalActiveOrders", getActiveOrders().size());

    return ResponseEntity.ok(pipeline);
  }

  /**
   * Returns all outstanding (URGENT, unresolved) service requests.
   *
   * @return list of outstanding service request summaries
   */
  @GetMapping("/service-requests")
  public ResponseEntity<List<Map<String, Object>>> getServiceRequests() {
    List<Alert> urgentAlerts =
        alertRepository.findByStatusOrderByCreatedAtAsc(
            AlertStatus.URGENT.name());

    List<Map<String, Object>> result = new ArrayList<>();
    for (Alert alert : urgentAlerts) {
      Map<String, Object> entry = new LinkedHashMap<>();
      entry.put("alertId", alert.getId());
      entry.put("tableId", alert.getTableId());
      entry.put("source", alert.getSource());
      entry.put("message", alert.getMessage());
      entry.put("shared", alert.isShared());
      entry.put("assignedWaiterId", alert.getAssignedWaiterId());
      entry.put("createdAt", alert.getCreatedAt());
      result.add(entry);
    }

    return ResponseEntity.ok(result);
  }

  /**
   * Returns the current stock levels and availability of all menu items.
   *
   * @return list of stock summaries ordered by stock status severity
   */
  @GetMapping("/stock")
  public ResponseEntity<List<Map<String, Object>>> getStock() {
    Iterable<MenuItem> items = menuItemRepository.findAll();

    List<Map<String, Object>> out = new ArrayList<>();
    List<Map<String, Object>> low = new ArrayList<>();
    List<Map<String, Object>> ok = new ArrayList<>();

    for (MenuItem item : items) {
      Map<String, Object> entry = new LinkedHashMap<>();
      entry.put("itemId", item.getId());
      entry.put("name", item.getName());
      entry.put("units", item.getUnits());
      entry.put("isAvailable", item.getIsAvailable());
      entry.put("price", item.getPrice());

      if (item.getUnits() == 0) {
        entry.put("stockStatus", "OUT");
        out.add(entry);
      } else if (item.getUnits() <= 10) {
        entry.put("stockStatus", "LOW");
        low.add(entry);
      } else {
        entry.put("stockStatus", "OK");
        ok.add(entry);
      }
    }

    List<Map<String, Object>> result = new ArrayList<>();
    result.addAll(out);
    result.addAll(low);
    result.addAll(ok);

    return ResponseEntity.ok(result);
  }

  /**
   * Returns all four dashboard sections in a single response.
   *
   * @return map containing tables, orders, serviceRequests, and stock
   */
  @GetMapping("/overview")
  public ResponseEntity<Map<String, Object>> getOverview() {
    Map<String, Object> overview = new LinkedHashMap<>();
    overview.put("tables", getTableStatuses().getBody());
    overview.put("orders", getOrderPipeline().getBody());
    overview.put("serviceRequests", getServiceRequests().getBody());
    overview.put("stock", getStock().getBody());
    return ResponseEntity.ok(overview);
  }

  /**
   * Returns all orders that are currently active.
   *
   * @return list of active customer orders
   */
  private List<CustomerOrder> getActiveOrders() {
    List<CustomerOrder> active = new ArrayList<>();
    active.addAll(orderRepository.findByStatus(Status.PENDING));
    active.addAll(orderRepository.findByStatus(Status.CONFIRMED));
    active.addAll(orderRepository.findByStatus(Status.ACKNOWLEDGED));
    active.addAll(orderRepository.findByStatus(Status.PREPARED));
    return active;
  }

  /**
   * Converts a list of orders into lightweight summary maps.
   *
   * @param orders list of orders to convert
   * @return list of order summary maps
   */
  private List<Map<String, Object>> toSummaryList(
      List<CustomerOrder> orders) {

    List<Map<String, Object>> summaries = new ArrayList<>();
    for (CustomerOrder order : orders) {
      summaries.add(toOrderSummary(order));
    }
    return summaries;
  }

  /**
   * Converts a single order into a lightweight summary map.
   *
   * @param order the order to convert
   * @return order summary map
   */
  private Map<String, Object> toOrderSummary(
      CustomerOrder order) {

    Map<String, Object> summary = new LinkedHashMap<>();
    summary.put("orderId", order.getId());
    summary.put("status", order.getStatus());
    summary.put("total", order.getTotal());
    summary.put("paid", order.isPaid());
    summary.put("timePlaced", order.getTimePlaced());
    summary.put("timeAcknowledged", order.getTimeAcknowledged());
    summary.put("timePrepared", order.getTimePrepared());
    summary.put("timeDelivered", order.getTimeDelivered());

    summary.put(
        "tableId",
        order.getTable() != null
            ? order.getTable().getId()
            : null);

    if (order.getWaiter() != null) {
      summary.put("waiterId", order.getWaiter().getId());
      summary.put(
          "waiterName",
          order.getWaiter().getFirstName() + " "
              + order.getWaiter().getLastName());
    } else {
      summary.put("waiterId", null);
      summary.put("waiterName", null);
    }

    return summary;
  }
}