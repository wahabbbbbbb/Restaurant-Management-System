package uk.ac.rhul.cs2810.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Represents a staff member awaiting manager approval.
 */
@Entity
@Table(name = "pending_staff")
public class PendingStaff {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true)
  private String email;
  private String firstName;
  private String lastName;
  private String password;
  private LocalDateTime requestedAt;

  /**
   * Default constructor required by JPA.
   */
  public PendingStaff() {
    this.requestedAt = LocalDateTime.now();
  }

  /**
   * Returns the id.
   *
   * @return the id
   */
  public Long getId() {
    return id;
  }

  /**
   * Returns the email.
   *
   * @return the email
   */
  public String getEmail() {
    return email;
  }

  /**
   * Sets the email.
   *
   * @param email the email to set
   */
  public void setEmail(String email) {
    this.email = email;
  }

  /**
   * Returns the first name.
   *
   * @return the first name
   */
  public String getFirstName() {
    return firstName;
  }

  /**
   * Sets the first name.
   *
   * @param firstName the first name to set
   */
  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  /**
   * Returns the last name.
   *
   * @return the last name
   */
  public String getLastName() {
    return lastName;
  }

  /**
   * Sets the last name.
   *
   * @param lastName the last name to set
   */
  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  /**
   * Returns the hashed password.
   *
   * @return the password
   */
  public String getPassword() {
    return password;
  }

  /**
   * Sets the hashed password.
   *
   * @param password the password to set
   */
  public void setPassword(String password) {
    this.password = password;
  }

  /**
   * Returns the time the request was made.
   *
   * @return the requestedAt timestamp
   */
  public LocalDateTime getRequestedAt() {
    return requestedAt;
  }

  /**
   * Sets the time the request was made.
   *
   * @param requestedAt the timestamp to set
   */
  public void setRequestedAt(LocalDateTime requestedAt) {
    this.requestedAt = requestedAt;
  }
}