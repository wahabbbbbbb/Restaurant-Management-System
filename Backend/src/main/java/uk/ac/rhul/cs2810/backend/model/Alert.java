package uk.ac.rhul.cs2810.backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

/**
 * Class for waiter alerts.
 */
@Entity
public class Alert {

  @Id
  @GeneratedValue
  private Long id;

  private Long tableId;
  private String status; // URGENT or RESOLVED
  private Long createdAt;
  private Long resolvedAt;

  // New fields
  private Long assignedWaiterId;
  private boolean shared;
  private String source; // CUSTOMER or WAITER
  private String message;

  /**
   * Constructor for Alerts.
   *
   * @param tableId Customer's table
   * @param status Status of Alert
   * @param createdAt time created
   */
  public Alert(Long tableId, String status, Long createdAt) {
    this.tableId = tableId;
    this.status = status;
    this.createdAt = createdAt;
    this.shared = false;
  }

  /**
   * Empty Constructor for Alerts.
   */
  public Alert() {}

  public Long getTableId() {
    return tableId;
  }

  public void setTableId(Long tableId) {
    this.tableId = tableId;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public Long getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Long createdAt) {
    this.createdAt = createdAt;
  }

  public Long getResolvedAt() {
    return resolvedAt;
  }

  public void setResolvedAt(Long resolvedAt) {
    this.resolvedAt = resolvedAt;
  }

  public Long getId() {
    return id;
  }

  public Long getAssignedWaiterId() {
    return assignedWaiterId;
  }

  public void setAssignedWaiterId(Long assignedWaiterId) {
    this.assignedWaiterId = assignedWaiterId;
  }

  public boolean isShared() {
    return shared;
  }

  public void setShared(boolean shared) {
    this.shared = shared;
  }

  public String getSource() {
    return source;
  }

  public void setSource(String source) {
    this.source = source;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }
}