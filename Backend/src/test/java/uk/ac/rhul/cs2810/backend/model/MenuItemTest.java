package uk.ac.rhul.cs2810.backend.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

public class MenuItemTest {

  @Test
  void setterAndGettersTest() {
    MenuItem item = new MenuItem();

    item.setId(2L);
    item.setName("Lasagna");
    item.setDescription("Lasagna Desc");
    item.setPrice(new BigDecimal("5.00"));
    item.setImage("resources/lasagna.jpg");
    item.setCalories(600);
    item.setTags(List.of("Dairy"));
    item.setCategory("Main");
    item.setIsAvailable(false);
    item.setPreparingTime(25);

    assertEquals(2L, item.getId());
    assertEquals("Lasagna", item.getName());
    assertEquals("Lasagna Desc", item.getDescription());
    assertEquals(new BigDecimal("5.00"), item.getPrice());
    assertEquals(600, item.getCalories());
    assertEquals(List.of("Dairy"), item.getTags());
    assertEquals("Main", item.getCategory());
    assertFalse(item.getIsAvailable());
    assertEquals(25, item.getPreparingTime());
  }

  @Test
  void settersWork() {
    MenuItem item = new MenuItem();

    item.setId(2L);
    item.setName("Pizza");
    item.setDescription("Cheesy");
    item.setPrice(new BigDecimal("9.99"));
    item.setCalories(600);
    item.setUnits(2);
    item.setIsAvailable(false);
    item.setPreparingTime(8);
    item.setCategory("Main");

    List<String> tags = new ArrayList<>();
    tags.add("Vegan");
    tags.add("Vegetarian");
    item.setTags(tags);

    assertEquals(2L, item.getId());
    assertEquals("Pizza", item.getName());
    assertEquals("Cheesy", item.getDescription());
    assertEquals(new BigDecimal("9.99"), item.getPrice());
    assertEquals(List.of("Vegan", "Vegetarian"), item.getTags());
    assertEquals("Main", item.getCategory());
    assertEquals(2, item.getUnits());
    assertEquals(8, item.getPreparingTime());
    assertFalse(item.getIsAvailable());
  }

  @Test
  void addTagWork() {
    MenuItem item = new MenuItem();
    item.setId(2L);
    item.setName("Pizza");
    item.setDescription("Cheesy");
    item.setPrice(new BigDecimal("9.99"));
    item.setCalories(600);
    item.setTags(List.of("Spicy", "Halal"));
    item.setCategory("Main");
    item.setUnits(2);
    item.setIsAvailable(false);
    item.setPreparingTime(8);

    assertTrue(item.getTags().contains("Spicy"));
    assertTrue(item.getTags().contains("Halal"));
  }

  @Test
  void setTagsNullBecomesEmptySet() {
    MenuItem item = new MenuItem();
    item.setId(2L);
    item.setName("Pizza");
    item.setDescription("Cheesy");
    item.setPrice(new BigDecimal("9.99"));
    item.setCalories(600);
    item.setUnits(2);
    item.setIsAvailable(false);
    item.setPreparingTime(8);
    item.setCategory("Main");

    item.setTags(null);

    assertNotNull(item.getTags());
    assertTrue(item.getTags().isEmpty());
  }
}
