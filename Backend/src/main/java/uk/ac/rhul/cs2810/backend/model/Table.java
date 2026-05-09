package uk.ac.rhul.cs2810.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a table in the restaurant.
 */
@Entity
@jakarta.persistence.Table(name = "customer_table")
public class Table {

  @Id
  private Long id;

  @OneToMany(mappedBy = "table")
  private List<CustomerOrder> orders;

  @ManyToOne
  @JoinColumn(name = "waiter_id")
  @JsonIgnoreProperties("assignedOrders")
  private Waiter waiter;

  /**
   * Default constructor.
   */
  public Table() {
    this.orders = new ArrayList<>();
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public void setWaiter(Waiter waiter) {
    this.waiter = waiter;
  }

  public Waiter getWaiter() {
    return waiter;
  }

  public void addOrder(CustomerOrder order) {
    orders.add(order);
  }

  public void removeOrder(CustomerOrder order) {
    orders.remove(order);
  }

  /**
   * Returns an order from the table if it exists.
   *
   * @param order the order to search for
   * @return the matching order
   */
  public CustomerOrder getOrder(CustomerOrder order) {
    for (CustomerOrder cursor : orders) {
      if (cursor.equals(order)) {
        return order;
      }
    }
    throw new RuntimeException("Order not found");
  }

  public List<CustomerOrder> getOrders() {
    return orders;
  }
}