package uk.ac.rhul.cs2810.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Contains X quantity of individual menu item to be attached to an order.
 */
@Entity
public class OrderItem {

  @Id
  @GeneratedValue
  private Long id;

  @ManyToOne
  @JoinColumn(name = "menu_id")
  private MenuItem item;

  private int quantity;

  @ManyToOne
  @JoinColumn(name = "order_id")
  @JsonIgnore
  private CustomerOrder order;

  private String request;

  public OrderItem() {}

  public OrderItem(MenuItem item) {
    this.item = item;
  }

  public CustomerOrder getOrder() {
    return order;
  }

  public void setOrder(CustomerOrder order) {
    this.order = order;
  }

  public MenuItem getItem() {
    return item;
  }

  public void setItem(MenuItem item) {
    this.item = item;
  }

  public int getQuantity() {
    return quantity;
  }

  public void setQuantity(int quantity) {
    this.quantity = quantity;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getRequest() {
    return request;
  }

  public void setRequest(String request) {
    this.request = request;
  }
}