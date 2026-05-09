package uk.ac.rhul.cs2810.backend.model;

import static uk.ac.rhul.cs2810.backend.model.Status.ACKNOWLEDGED;
import static uk.ac.rhul.cs2810.backend.model.Status.CANCELED;
import static uk.ac.rhul.cs2810.backend.model.Status.CLOSED;
import static uk.ac.rhul.cs2810.backend.model.Status.CONFIRMED;
import static uk.ac.rhul.cs2810.backend.model.Status.DELIVERED;
import static uk.ac.rhul.cs2810.backend.model.Status.PENDING;
import static uk.ac.rhul.cs2810.backend.model.Status.PREPARED;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Contains the status and details of an order.
 * OrderItem contains individual item data.
 * Total indicates the total cost of the order.
 */
@Entity
public class CustomerOrder {
  @Id
  @GeneratedValue
  private Long id;

  // Existing timestamps
  private LocalDateTime timeDelivered;
  private LocalDateTime timePlaced;

  // New kitchen-tracking timestamps
  private LocalDateTime timeAcknowledged;
  private LocalDateTime timePrepared;

  @Enumerated(EnumType.STRING)
  private Status status;

  private BigDecimal total;
  private boolean paid;

  @ManyToOne
  @JoinColumn(name = "waiter_id")
  @JsonIgnoreProperties("assignedOrders")
  private Waiter waiter;

  @ManyToOne
  @JoinColumn(name = "table_id")
  @JsonIgnoreProperties("orders")
  private Table table;

  @OneToMany(mappedBy = "order", cascade = CascadeType.REMOVE, orphanRemoval = true)
  @JsonIgnoreProperties("order")
  private List<OrderItem> items = new ArrayList<>();

  /**
   * Default constructor for an order.
   */
  public CustomerOrder() {
    this.timeDelivered = null;
    this.timePlaced = LocalDateTime.now();
    this.timeAcknowledged = null;
    this.timePrepared = null;
    this.status = PENDING;
  }

  /**
   * Returns the order id.
   *
   * @return the order id
   */
  public Long getId() {
    return id;
  }

  /**
   * Returns whether the waiter has confirmed the order.
   *
   * @return true if waiter confirmed
   */
  public boolean isWaiterConfirmed() {
    return status != null && (status.equals(CONFIRMED)
        || status.equals(ACKNOWLEDGED)
        || status.equals(PREPARED)
        || status.equals(DELIVERED));
  }

  /**
   * Sets the order as waiter confirmed if the provided status is CONFIRMED.
   *
   * @param status the incoming status
   */
  @JsonIgnore
  public void setWaiterConfirmed(Status status) {
    if (status.equals(CONFIRMED)) {
      this.status = status;
    }
  }

  /**
   * Sets the order as waiter canceled if the provided status is CANCELED.
   *
   * @param status the incoming status
   */
  public void setWaiterCanceled(Status status) {
    if (status.equals(CANCELED)) {
      this.status = status;
      this.timeDelivered = LocalDateTime.now();
    }
  }

  /**
   * Sets the order as delivered if the provided status is DELIVERED.
   *
   * @param status the incoming status
   */
  @JsonIgnore
  public void setDelivered(Status status) {
    if (status.equals(DELIVERED)) {
      this.status = status;
      this.timeDelivered = LocalDateTime.now();
    }
  }

  /**
   * Returns whether the order is delivered or closed.
   *
   * @return true if delivered or closed
   */
  public boolean isDelivered() {
    return status != null && (status.equals(DELIVERED) || status.equals(CLOSED));
  }

  /**
   * Returns whether the kitchen has confirmed the order.
   *
   * @return true if kitchen confirmed
   */
  public boolean isKitchenConfirmed() {
    return status != null && (status.equals(ACKNOWLEDGED)
        || status.equals(PREPARED)
        || status.equals(DELIVERED));
  }

  /**
   * Sets the order as kitchen confirmed if the provided status is ACKNOWLEDGED.
   *
   * @param status the incoming status
   */
  @JsonIgnore
  public void setKitchenConfirmed(Status status) {
    if (status.equals(ACKNOWLEDGED)) {
      this.status = status;
      if (this.timeAcknowledged == null) {
        this.timeAcknowledged = LocalDateTime.now();
      }
    }
  }

  /**
   * Sets the order as prepared if the provided status is PREPARED.
   *
   * @param status the incoming status
   */
  @JsonIgnore
  public void setPrepared(Status status) {
    if (status.equals(PREPARED)) {
      this.status = status;
      this.timePrepared = LocalDateTime.now();
    }
  }

  /**
   * Sets the order as kitchen rejected if the provided status is CANCELED.
   *
   * @param status the incoming status
   */
  @JsonIgnore
  public void setKitchenRejected(Status status) {
    if (status.equals(CANCELED)) {
      this.status = status;
      this.timeDelivered = LocalDateTime.now();
    }
  }

  /**
   * Returns the order status.
   *
   * @return the order status
   */
  public Status getStatus() {
    return status;
  }

  /**
   * Sets the order status.
   *
   * @param status the new status
   */
  public void setStatus(Status status) {
    this.status = status;
  }

  /**
   * Returns the delivered time.
   *
   * @return the delivered time
   */
  public LocalDateTime getTimeDelivered() {
    return timeDelivered;
  }

  /**
   * Sets the delivered time.
   *
   * @param timeDelivered the delivered time
   */
  public void setTimeDelivered(LocalDateTime timeDelivered) {
    this.timeDelivered = timeDelivered;
  }

  /**
   * Returns the placed time.
   *
   * @return the placed time
   */
  public LocalDateTime getTimePlaced() {
    return timePlaced;
  }

  /**
   * Sets the placed time.
   *
   * @param timePlaced the placed time
   */
  public void setTimePlaced(LocalDateTime timePlaced) {
    this.timePlaced = timePlaced;
  }

  /**
   * Returns the time kitchen acknowledged the order.
   *
   * @return the acknowledged time
   */
  public LocalDateTime getTimeAcknowledged() {
    return timeAcknowledged;
  }

  /**
   * Sets the time kitchen acknowledged the order.
   *
   * @param timeAcknowledged the acknowledged time
   */
  public void setTimeAcknowledged(LocalDateTime timeAcknowledged) {
    this.timeAcknowledged = timeAcknowledged;
  }

  /**
   * Returns the time kitchen marked the order prepared.
   *
   * @return the prepared time
   */
  public LocalDateTime getTimePrepared() {
    return timePrepared;
  }

  /**
   * Sets the time kitchen marked the order prepared.
   *
   * @param timePrepared the prepared time
   */
  public void setTimePrepared(LocalDateTime timePrepared) {
    this.timePrepared = timePrepared;
  }

  /**
   * Returns the order total.
   *
   * @return the total
   */
  public BigDecimal getTotal() {
    return total;
  }

  /**
   * Sets the order total.
   *
   * @param total the total
   */
  public void setTotal(BigDecimal total) {
    this.total = total;
  }

  /**
   * Returns whether the order is paid.
   *
   * @return true if paid
   */
  public boolean isPaid() {
    return paid;
  }

  /**
   * Sets whether the order is paid.
   *
   * @param paid the paid flag
   */
  public void setPaid(boolean paid) {
    this.paid = paid;
  }

  /**
   * Returns the assigned waiter.
   *
   * @return the waiter
   */
  public Waiter getWaiter() {
    return waiter;
  }

  /**
   * Sets the assigned waiter.
   *
   * @param waiter the waiter
   */
  public void setWaiter(Waiter waiter) {
    this.waiter = waiter;
  }

  /**
   * Sets the order id.
   *
   * @param id the order id
   */
  public void setId(Long id) {
    this.id = id;
  }

  /**
   * Returns the table.
   *
   * @return the table
   */
  public Table getTable() {
    return table;
  }

  /**
   * Sets the table.
   *
   * @param table the table
   */
  public void setTable(Table table) {
    this.table = table;
  }

  /**
   * Returns the order items.
   *
   * @return the items
   */
  public List<OrderItem> getItems() {
    return items;
  }

  /**
   * Sets the order items.
   *
   * @param items the order items
   */
  public void setItems(List<OrderItem> items) {
    this.items = items;
  }

  /**
   * Adds a list of items to this order.
   *
   * @param newItems items to add
   */
  public void addItems(List<OrderItem> newItems) {
    for (OrderItem item : newItems) {
      this.items.add(item);
    }
  }
}