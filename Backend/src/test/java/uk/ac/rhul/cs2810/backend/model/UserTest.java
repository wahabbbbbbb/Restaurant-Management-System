package uk.ac.rhul.cs2810.backend.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the User model.
 */
public class UserTest {

  private User user;

  /**
   * Sets up a fresh User instance before each test.
   */
  @BeforeEach
  public void setUp() {
    user = new User();
  }

  /**
   * Tests that a new User has null fields by default.
   */
  @Test
  public void newUser_defaultFields_areNull() {
    assertNull(user.getEmail());
    assertNull(user.getUsername());
    assertNull(user.getPassword());
    assertNull(user.getRole());
  }

  /**
   * Tests that setEmail and getEmail work correctly.
   */
  @Test
  public void setEmail_validEmail_returnsEmail() {
    user.setEmail("mzain@gmail.com");
    assertEquals("mzain@gmail.com", user.getEmail());
  }

  /**
   * Tests that setUsername and getUsername work correctly.
   */
  @Test
  public void setUsername_validUsername_returnsUsername() {
    user.setUsername("mzain");
    assertEquals("mzain", user.getUsername());
  }

  /**
   * Tests that setPassword and getPassword work correctly.
   */
  @Test
  public void setPassword_validPassword_returnsPassword() {
    user.setPassword("password");
    assertEquals("password", user.getPassword());
  }

  /**
   * Tests that setRole and getRole work correctly.
   */
  @Test
  public void setRole_validRole_returnsRole() {
    user.setRole("WAITER");
    assertEquals("WAITER", user.getRole());
  }

  /**
   * Tests that setStaffCode and getStaffCode work correctly.
   */
  @Test
  public void setStaffCode_validCode_returnsCode() {
    user.setStaffCode(42069);
    assertEquals(42069, user.getStaffCode());
  }

  /**
   * Tests all three valid roles can be set.
   */
  @Test
  public void setRole_kitchenRole_returnsKitchen() {
    user.setRole("KITCHEN");
    assertEquals("KITCHEN", user.getRole());
  }

  /**
   * Tests manager role can be set.
   */
  @Test
  public void setRole_managerRole_returnsManager() {
    user.setRole("MANAGER");
    assertEquals("MANAGER", user.getRole());
  }

  /**
   * Tests that staff code defaults to zero for a new user.
   */
  @Test
  public void newUser_defaultStaffCode_isZero() {
    assertEquals(0, user.getStaffCode());
  }
}