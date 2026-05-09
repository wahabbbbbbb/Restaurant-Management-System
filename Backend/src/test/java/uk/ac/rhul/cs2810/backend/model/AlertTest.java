package uk.ac.rhul.cs2810.backend.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Class to test Alert Class.
 */
public class AlertTest {

  @Test
  void gettersAndSettersTest() {
    Alert alert = new Alert();
    alert.setTableId(1L);
    alert.setStatus("URGENT");
    alert.setCreatedAt(10L);

    assertEquals(1L, alert.getTableId());
    assertEquals("URGENT", alert.getStatus());
    assertEquals(10L, alert.getCreatedAt());

  }
}
