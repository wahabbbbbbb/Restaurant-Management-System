package uk.ac.rhul.cs2810.backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Class for Customers.
 */
@Entity
public class Customer {

  @Id
  private long id;

  private long tableId;
  private String firstName;
  private String lastName;
  private String email;

  /**
   * Constructor for Customer class.
   *
   * @param id Unique identifier for Customer
   * @param tableId table number
   * @param firstName Customer's first name
   * @param lastName Customer's last name
   * @param email Customer's email
   */
  public Customer(long id, long tableId, String firstName, String lastName, String email) {
    this.id = id;
    this.tableId = tableId;
    this.firstName = firstName;
    this.lastName = lastName;
    this.email = email;

  }

  /**
   * Empty constructor for Customer class.
   */
  public Customer() {

  }

  /**
   * Receives Call Waiter requests from frontend.
   *
   * @return Table ID where help is needed
   */
  public long callWaiter() {
    return this.tableId;
  }
  // GETTERS AND SETTERS

  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }

  public long getTableId() {
    return tableId;
  }

  public void setTableId(long tableId) {
    this.tableId = tableId;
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

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }



}

