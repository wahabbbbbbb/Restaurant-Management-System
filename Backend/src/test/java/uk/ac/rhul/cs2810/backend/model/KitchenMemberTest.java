package uk.ac.rhul.cs2810.backend.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class KitchenMemberTest {

  private KitchenMember kitchenTm;

  @BeforeEach
  public void setUp() {
    kitchenTm = new KitchenMember(0, "James", "Patterson", "jamesP", "jamesp@gmail.com");
  }

  // Getters tests
  @Test
  public void testGetId() {
    assertEquals(0, kitchenTm.getId());
  }

  @Test
  public void testGetFirstName() {
    assertEquals("James", kitchenTm.getFirstName());
  }

  @Test
  public void testGetLastName() {
    assertEquals("Patterson", kitchenTm.getLastName());
  }
  
  @Test
  public void testGetUserName() {
    assertEquals("jamesP", kitchenTm.getUserName());
  }

  @Test
  public void testGetEmail() {
    assertEquals("jamesp@gmail.com", kitchenTm.getEmail());
  }

  // Setters tests
  @Test
  public void testSetId() {
    kitchenTm.setId(1);
    assertEquals(1, kitchenTm.getId());
  }

  @Test
  public void testSetFirstName() {
    kitchenTm.setFirstName("Mark");
    assertEquals("Mark", kitchenTm.getFirstName());
  }

  @Test
  public void testSetLastName() {
    kitchenTm.setLastName("Henry");
    assertEquals("Henry", kitchenTm.getLastName());
  }
  
  @Test
  public void testUserName() {
    kitchenTm.setUserName("markH");
    assertEquals("markH", kitchenTm.getUserName());
  }

  @Test
  public void testSetEmail() {
    kitchenTm.setEmail("markh@gmail.com");
    assertEquals("markh@gmail.com", kitchenTm.getEmail());
  }
}
