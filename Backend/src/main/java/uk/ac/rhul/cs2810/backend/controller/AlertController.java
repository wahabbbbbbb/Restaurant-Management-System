package uk.ac.rhul.cs2810.backend.controller;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.backend.model.Alert;
import uk.ac.rhul.cs2810.backend.model.AlertStatus;
import uk.ac.rhul.cs2810.backend.model.Table;
import uk.ac.rhul.cs2810.backend.model.Waiter;
import uk.ac.rhul.cs2810.backend.repository.AlertRepository;
import uk.ac.rhul.cs2810.backend.repository.TableRepository;

/**
 * REST controller for Alerts.
 */
@RestController
@CrossOrigin(origins = "*")
public class AlertController {

  private final AlertRepository alertRepository;
  private final TableRepository tableRepository;

  /**
   * Constructor for AlertController.
   *
   * @param alertRepository Accesses CrudRepo for Alert class
   * @param tableRepository accesses table assignments
   */
  public AlertController(AlertRepository alertRepository, TableRepository tableRepository) {
    this.alertRepository = alertRepository;
    this.tableRepository = tableRepository;
  }

  /**
   * Allows the customer to call the waiter assigned to their table.
   *
   * @param params map containing table
   * @return created alert
   */
  @PostMapping(value = "/alerts/call-waiter")
  public ResponseEntity<Alert> callWaiter(@RequestBody Map<String, String> params) {
    Long tableId = Long.valueOf(params.get("table"));

    Table table = tableRepository.findById(tableId).orElse(null);
    if (table == null) {
      return ResponseEntity.badRequest().build();
    }

    Waiter assignedWaiter = table.getWaiter();
    if (assignedWaiter == null) {
      return ResponseEntity.badRequest().build();
    }

    List<Alert> existing = alertRepository.findByStatusAndTableIdAndAssignedWaiterIdAndShared(
        AlertStatus.URGENT.name(), tableId, assignedWaiter.getId(), false);

    if (!existing.isEmpty()) {
      return ResponseEntity.ok(existing.get(0));
    }

    Alert alert = new Alert(tableId, AlertStatus.URGENT.name(), System.currentTimeMillis());
    alert.setAssignedWaiterId(assignedWaiter.getId());
    alert.setShared(false);
    alert.setSource("CUSTOMER");
    alert.setMessage("Customer requested help");

    return ResponseEntity.ok(alertRepository.save(alert));
  }

  /**
   * Creates a shared waiter alert visible to all waiters.
   * This is used when a waiter clicks the bell icon on their dashboard.
   *
   * @param params map containing table, waiter_id, and optional order_id/message
   * @return created alert
   */
  @PostMapping(value = "/alerts/waiter-request")
  public ResponseEntity<Alert> createSharedWaiterAlert(@RequestBody Map<String, String> params) {
    Long tableId = Long.valueOf(params.get("table"));
    String waiterIdValue = params.get("waiter_id");
    Long waiterId = waiterIdValue == null ? null : Long.valueOf(waiterIdValue);

    List<Alert> existing = alertRepository.findByStatusAndTableIdAndShared(
        AlertStatus.URGENT.name(), tableId, true);

    if (!existing.isEmpty()) {
      return ResponseEntity.ok(existing.get(0));
    }

    Alert alert = new Alert(tableId, AlertStatus.URGENT.name(), System.currentTimeMillis());
    alert.setAssignedWaiterId(waiterId);
    alert.setShared(true);
    alert.setSource("WAITER");

    String orderId = params.get("order_id");
    if (orderId != null && !orderId.isBlank()) {
      alert.setMessage("Waiter requested assistance for order #" + orderId);
    } else {
      alert.setMessage("Waiter requested assistance");
    }

    return ResponseEntity.ok(alertRepository.save(alert));
  }

  /**
   * Returns all alerts.
   *
   * @return all alerts
   */
  @GetMapping(value = "/alerts")
  public Iterable<Alert> getAllAlerts() {
    return alertRepository.findAll();
  }

  /**
   * Returns all urgent alerts.
   *
   * @return urgent alerts
   */
  @GetMapping(value = "/alerts/urgent")
  public List<Alert> getUrgentAlerts() {
    return alertRepository.findByStatusOrderByCreatedAtAsc(AlertStatus.URGENT.name());
  }

  /**
   * Returns private alerts for a waiter's assigned tables.
   *
   * @param waiterId waiter id
   * @return that waiter's private alerts
   */
  @GetMapping(value = "/alerts/waiter/{waiterId}/mine")
  public List<Alert> getMyAlerts(@PathVariable Long waiterId) {
    return alertRepository.findByStatusAndAssignedWaiterIdAndSharedOrderByCreatedAtAsc(
        AlertStatus.URGENT.name(), waiterId, false);
  }

  /**
   * Returns alerts shared with all waiters.
   *
   * @return shared alerts
   */
  @GetMapping(value = "/alerts/shared")
  public List<Alert> getSharedAlerts() {
    return alertRepository.findByStatusAndSharedOrderByCreatedAtAsc(
        AlertStatus.URGENT.name(), true);
  }

  /**
   * Shares an existing private alert with all waiters.
   *
   * @param id alert id
   * @return updated alert
   */
  @PatchMapping(value = "/alerts/{id}/share")
  public Alert shareAlert(@PathVariable Long id) {
    Alert alert = alertRepository.findById(id).orElseThrow();
    alert.setShared(true);
    return alertRepository.save(alert);
  }

  /**
   * Allows the waiter to resolve an alert.
   *
   * @param id Alert id
   * @return resolved Alert
   */
  @PatchMapping(value = "/alerts/{id}/resolve")
  public Alert resolveAlert(@PathVariable Long id) {
    Alert alert = alertRepository.findById(id).orElseThrow();
    alert.setStatus(AlertStatus.RESOLVED.name());
    alert.setResolvedAt(System.currentTimeMillis());
    return alertRepository.save(alert);
  }
}