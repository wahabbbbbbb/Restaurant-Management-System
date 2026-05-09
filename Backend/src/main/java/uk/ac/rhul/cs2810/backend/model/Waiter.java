package uk.ac.rhul.cs2810.backend.model;

import static uk.ac.rhul.cs2810.backend.model.Status.CANCELED;
import static uk.ac.rhul.cs2810.backend.model.Status.CONFIRMED;
import static uk.ac.rhul.cs2810.backend.model.Status.DELIVERED;
import static uk.ac.rhul.cs2810.backend.model.Status.ERROR;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

/**
 * Waiters should probably have full name and login credentials.
 * Will want a list of the assignedOrders a waiter has confirmed.
 */
@Entity
public class Waiter {

  @Id
  private Long id;
  private String firstName;
  private String lastName;
  private String username;
  private String email;
  private boolean isOnline;

  @OneToMany(mappedBy = "waiter")
  private List<CustomerOrder> assignedOrders;

  @OneToMany
  private List<Table> tables;

  /**
   * Constructor for waiter.
   *
   * @param id        Waiter id.
   * @param firstName Waiter firstname.
   * @param lastName  Waiter lastname.
   * @param username  Waiter username.
   * @param email     Waiter email.
   */
  public Waiter(Long id, String firstName, String lastName, String username, String email) {
    this.id = id;
    this.firstName = firstName;
    this.lastName = lastName;
    this.username = username;
    this.email = email;
    this.assignedOrders = new ArrayList<>();
    this.tables = new ArrayList<>();
  }

  /**
   * Default constructor required by JPA.
   */
  public Waiter() {
    this.assignedOrders = new ArrayList<>();
    this.tables = new ArrayList<>();
  }

  /**
   * Confirms an order and adds to list of assigned orders.
   *
   * @param order An order of type Order.
   */
  public void assignOrder(CustomerOrder order) {
    if (!assignedOrders.contains(order)) {
      this.assignedOrders.add(order);
    }
  }

  /**
   * Cancels an order and removes it from the list of assigned orders.
   *
   * @param order An order of type Order
   * @throws IndexOutOfBoundsException throws an exception if there is no order available
   */
  public void cancelOrder(CustomerOrder order) throws IndexOutOfBoundsException {
    if (this.assignedOrders.isEmpty()) {
      throw new IndexOutOfBoundsException("No Order Found");
    }
    if (assignedOrders.contains(order)) {
      order.setWaiterCanceled(CANCELED);
      this.assignedOrders.remove(order);
    }
  }
  
  /**
   * Changes the status of an order that the waiter is responsible for.
   *
   * @param order An order of type Order
   * @param newStatus the status which is to be set by the waiter
   * @throws IllegalArgumentException if the order is null, the status is null,
   *         the order is not assigned to this waiter, this status is not to be set
   *         by the waiter
   */
  public void updateOrderStatus(CustomerOrder order, Status newStatus) {
    if (order == null || newStatus == null) {
      throw new IllegalArgumentException("Order or status cannot be null");
    }
    // Must be an order this waiter is assigned to
    if (!assignedOrders.contains(order)) {
      throw new IllegalArgumentException("Order not assigned to this waiter");
    }

    // Only allow waiter-specific actions
    if (newStatus == CONFIRMED) {
      order.setWaiterConfirmed(newStatus);
    } else if (newStatus == DELIVERED) {
      order.setDelivered(newStatus);
    } else if (newStatus == ERROR) {
      order.setStatus(newStatus);
    } else {
      throw new IllegalArgumentException("Invalid status for waiter");
    }
  }

  public List<CustomerOrder> getAssignedOrders() {
    return assignedOrders;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public void setTables(List<Table> tables) {
    this.tables = tables;
  }

  public List<Table> getTables() {
    return tables;
  }

  public void addTable(Table table) {
    this.tables.add(table);
  }

  public boolean isOnline() {
    return isOnline;
  }

  public void setOnline(boolean isOnline) {
    this.isOnline = isOnline;
  }
}
