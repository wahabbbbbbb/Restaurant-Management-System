package uk.ac.rhul.cs2810.backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entity representing a registered user.
 */
@Entity
@Table(name = "users")
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String email;
  private String firstName;
  private String lastName;
  private String username;
  private String password;
  private String role;
  private int staffCode;
  private boolean isOnline;

  /**
   * Default constructor required by JPA.
   */
  public User() {}

  /**
   * Returns the user's ID.
   *
   * @return the id
   */
  public Long getId() {
    return id;
  }

  /**
   * Returns the user's email address.
   *
   * @return the email
   */
  public String getEmail() {
    return email;
  }

  /**
   * Sets the user's email address.
   *
   * @param email the email to set
   */
  public void setEmail(String email) {
    this.email = email;
  }

  /**
   * Returns the user's first name.
   *
   * @return the first name
   */
  public String getFirstName() {
    return firstName;
  }

  /**
   * Sets the user's first name.
   *
   * @param firstName the first name to set
   */
  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  /**
   * Returns the user's last name.
   *
   * @return the last name
   */
  public String getLastName() {
    return lastName;
  }

  /**
   * Sets the user's last name.
   *
   * @param lastName the last name to set
   */
  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  /**
   * Returns the username.
   *
   * @return the username
   */
  public String getUsername() {
    return username;
  }

  /**
   * Sets the username.
   *
   * @param username the username to set
   */
  public void setUsername(String username) {
    this.username = username;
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
   * Sets the password.
   *
   * @param password the password to set
   */
  public void setPassword(String password) {
    this.password = password;
  }

  /**
   * Returns the user's role.
   *
   * @return the role
   */
  public String getRole() {
    return role;
  }

  /**
   * Sets the user's role.
   *
   * @param role the role to set
   */
  public void setRole(String role) {
    this.role = role;
  }

  /**
   * Returns the staff code.
   *
   * @return the staffCode
   */
  public int getStaffCode() {
    return staffCode;
  }

  /**
   * Sets the staff code.
   *
   * @param staffCode the staffCode to set
   */
  public void setStaffCode(int staffCode) {
    this.staffCode = staffCode;
  }

  /**
   * Returns whether the user is currently online.
   *
   * @return true if online
   */
  public boolean isOnline() {
    return isOnline;
  }

  /**
   * Sets the user's online status.
   *
   * @param isOnline true if online
   */
  public void setOnline(boolean isOnline) {
    this.isOnline = isOnline;
  }
}