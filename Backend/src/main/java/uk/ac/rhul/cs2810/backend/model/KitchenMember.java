package uk.ac.rhul.cs2810.backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Represents a member of the kitchen team.
 */
@Entity
@Table(name = "kitchen_member")
public class KitchenMember {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private long id;

  private String firstName;
  private String lastName;
  private String userName;
  private String email;

  /**
   * Default constructor required by JPA.
   */
  public KitchenMember() {
  }

  /**
   * Constructor for the KitchenMember class. Initialises a new team member with the given
   * attributes.
   *
   * @param id the unique ID of the kitchen team member
   * @param firstName the first name of the team member
   * @param lastName the last name of the team member
   * @param userName the username of the team member
   * @param email the email of the team member
   */
  public KitchenMember(long id, String firstName, String lastName, String userName, String email) {
    this.id = id;
    this.firstName = firstName;
    this.lastName = lastName;
    this.userName =  userName;   
    this.email = email;
  }

  // Getters
  /**
   * Returns the ID of the kitchen team member.
   *
   * @return the member's ID
   */
  public long getId() {
    return id;
  }

  /**
   * Returns the first name of the kitchen team member.
   *
   * @return the member's first name
   */
  public String getFirstName() {
    return firstName;
  }

  /**
   * Returns the last name of the kitchen team member.
   *
   * @return the member's last name
   */
  public String getLastName() {
    return lastName;
  }
  
  /**
   * Returns the username of the kitchen team member.
   *
   * @return the member's username
   */
  public String getUserName() {
    return userName;
  }
  
  /**
   * Returns the email of the kitchen team member.
   *
   * @return the member's email
   */
  public String getEmail() {
    return email;
  }

  // Setters
  /**
   * Sets the ID of the kitchen team member.
   *
   * @param id the member's ID
   */
  public void setId(long id) {
    this.id = id;
  }

  /**
   * Sets the first name of the kitchen team member.
   *
   * @param firstName the member's first name
   */
  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  /**
   * Sets the last name of the kitchen team member.
   *
   * @param lastName the member's last name
   */
  public void setLastName(String lastName) {
    this.lastName = lastName;
  }
  
  /**
   * Sets the username of the kitchen team member.
   *
   * @param userName the member's last name
   */
  public void setUserName(String userName) {
    this.userName = userName;
  }

  /**
   * Sets the email of the kitchen team member.
   *
   * @param email the member's email
   */
  public void setEmail(String email) {
    this.email = email;
  }
}
