package uk.ac.rhul.cs2810.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.junit.jupiter.api.BeforeEach;

import com.fasterxml.jackson.databind.ObjectMapper;

import uk.ac.rhul.cs2810.backend.model.MenuItem;
import uk.ac.rhul.cs2810.backend.repository.MenuItemRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
public class MenuItemControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private MenuItemRepository menuItemRepository;

  private MenuItem item;

  @BeforeEach
  void beforeEach() {
    menuItemRepository.deleteAll();
    item = new MenuItem();
    item.setName("Burger");
    item.setDescription("Basic");
    item.setPrice(new BigDecimal("5.00"));
    item.setTags(List.of("Main"));
    item.setUnits(2);
    item.setIsAvailable(true);
    item.setPreparingTime(4.0);
    item.setCalories(0);
    item.setCostPrice(0.0);
    item = menuItemRepository.save(item);
  }

  @WithMockUser
  @Test
  void updateMenuItemTest() throws Exception {
    Map<String, Object> vars = new HashMap<>();
    vars.put("id", Long.toString(item.getId()));
    vars.put("name", "Cheese Burger");
    vars.put("description", "With cheese");
    vars.put("price", "6.50");
    vars.put("image", "resources/lasagna.jpg");
    vars.put("tags", "spicy,vegetarian");
    vars.put("units", "2");
    vars.put("isAvailable", "false");
    vars.put("preparingTime", "4.0");
    vars.put("calories", 500);

    String responseBody = mockMvc.perform(
        MockMvcRequestBuilders.post("/menuItem/update")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(vars))
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    MenuItem updated = objectMapper.readValue(responseBody, MenuItem.class);

    assertEquals(item.getId(), updated.getId());
    assertEquals("Cheese Burger", updated.getName());
    assertEquals("With cheese", updated.getDescription());
    assertEquals(new BigDecimal("6.50"), updated.getPrice());
    assertFalse(updated.getIsAvailable());

    List<String> expectedTags = new ArrayList<>();
    expectedTags.add("spicy");
    expectedTags.add("vegetarian");
    assertEquals(expectedTags, updated.getTags());

    MenuItem fromDb = menuItemRepository.findById(item.getId()).orElseThrow();
    assertEquals("Cheese Burger", fromDb.getName());
    assertEquals(new BigDecimal("6.50"), fromDb.getPrice());
    assertEquals(expectedTags, fromDb.getTags());
  }

  @WithMockUser
  @Test
  void updateMenuItem_missingId_throwsNoSuchElementException() throws Exception {
    Map<String, String> vars = new HashMap<>();
    vars.put("id", "999999");
    vars.put("name", "X");
    vars.put("description", "X");
    vars.put("price", "1.0");
    vars.put("tags", "X");
    vars.put("units", "2");
    vars.put("isAvailable", "true");
    vars.put("preparingTime", "4.0");

    Exception ex = assertThrows(Exception.class, () ->
        mockMvc.perform(
            MockMvcRequestBuilders.post("/menuItem/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(vars))
                .accept(MediaType.APPLICATION_JSON)
        ).andReturn()
    );

    Throwable root = ex;
    while (root.getCause() != null) {
      root = root.getCause();
    }

    assertEquals(NoSuchElementException.class, root.getClass());
  }

  @WithMockUser
  @Test
  void getMenuTest() throws Exception {
    mockMvc.perform(
        MockMvcRequestBuilders.get("/menu")
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isOk());
  }

  @WithMockUser
  @Test
  void getMenuItemByIdTest() throws Exception {
    mockMvc.perform(
        MockMvcRequestBuilders.get("/menu/" + item.getId())
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isOk());
  }

  @WithMockUser
  @Test
  void getMenuItemById_notFound_returns404() throws Exception {
    mockMvc.perform(
        MockMvcRequestBuilders.get("/menu/999999")
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isNotFound());
  }

  @WithMockUser
  @Test
  void createMenuItemTest() throws Exception {
    Map<String, String> vars = new HashMap<>();
    vars.put("name", "Pizza");
    vars.put("description", "Margherita pizza");
    vars.put("price", "8.99");
    vars.put("image", "resources/pizza.jpg");
    vars.put("tags", "Vegetarian");
    vars.put("units", "5");
    vars.put("isAvailable", "true");
    vars.put("preparingTime", "15.0");
    vars.put("calories", "600");

    String responseBody = mockMvc.perform(
        MockMvcRequestBuilders.post("/menu/create")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(vars))
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    MenuItem created = objectMapper.readValue(responseBody, MenuItem.class);

    assertEquals("Pizza", created.getName());
    assertEquals(new BigDecimal("8.99"), created.getPrice());
    assertTrue(created.getIsAvailable());
    assertEquals(List.of("Vegetarian"), created.getTags());

    MenuItem fromDb = menuItemRepository.findById(created.getId()).orElseThrow();
    assertEquals("Pizza", fromDb.getName());
  }

  @WithMockUser
  @Test
  void deleteMenuItemTest() throws Exception {
    mockMvc.perform(
        MockMvcRequestBuilders.delete("/menu/" + item.getId())
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isOk());

    assertFalse(menuItemRepository.findById(item.getId()).isPresent());
  }

  @WithMockUser
  @Test
  void deleteMenuItem_notFound_returns404() throws Exception {
    mockMvc.perform(
        MockMvcRequestBuilders.delete("/menu/999999")
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isNotFound());
  }

  @WithMockUser
  @Test
  void getMinPrice_returnsCorrectMinimumPrice() throws Exception {
    item.setCostPrice(4.00);
    menuItemRepository.save(item);

    String body = mockMvc.perform(
        MockMvcRequestBuilders.get("/menu/" + item.getId() + "/minPrice")
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    double minPrice = Double.parseDouble(body);
    // 4.00 / 0.40 = 10.00
    assertEquals(10.00, minPrice, 0.0001);
  }

  @WithMockUser
  @Test
  void getMinPrice_notFound_returns404() throws Exception {
    mockMvc.perform(
        MockMvcRequestBuilders.get("/menu/999999/minPrice")
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isNotFound());
  }

  @WithMockUser
  @Test
  void getMinPrice_zeroCostPrice_returnsZero() throws Exception {
    item.setCostPrice(0.0);
    menuItemRepository.save(item);

    String body = mockMvc.perform(
        MockMvcRequestBuilders.get("/menu/" + item.getId() + "/minPrice")
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    double minPrice = Double.parseDouble(body);
    assertEquals(0.0, minPrice, 0.0001);
  }

  @WithMockUser
  @Test
  void createMenuItemWithCostPrice_storesCostPrice() throws Exception {
    Map<String, String> vars = new HashMap<>();
    vars.put("name", "Tacos");
    vars.put("description", "Beef tacos");
    vars.put("price", "12.00");
    vars.put("image", "");
    vars.put("tags", "Main");
    vars.put("units", "5");
    vars.put("isAvailable", "true");
    vars.put("preparingTime", "10.0");
    vars.put("calories", "400");
    vars.put("costPrice", "4.80");

    String body = mockMvc.perform(
        MockMvcRequestBuilders.post("/menu/create")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(vars))
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    MenuItem created = objectMapper.readValue(body, MenuItem.class);
    assertEquals(4.80, created.getCostPrice(), 0.0001);

    MenuItem fromDb = menuItemRepository.findById(created.getId()).orElseThrow();
    assertEquals(4.80, fromDb.getCostPrice(), 0.0001);
  }

  @WithMockUser
  @Test
  void updateMenuItemCostPrice_updatesCostPrice() throws Exception {
    Map<String, String> vars = new HashMap<>();
    vars.put("id", Long.toString(item.getId()));
    vars.put("name", item.getName());
    vars.put("description", item.getDescription());
    vars.put("price", "5.00");
    vars.put("image", "");
    vars.put("tags", "Main");
    vars.put("units", "2");
    vars.put("isAvailable", "true");
    vars.put("preparingTime", "4.0");
    vars.put("calories", "0");
    vars.put("costPrice", "2.00");

    String body = mockMvc.perform(
        MockMvcRequestBuilders.post("/menuItem/update")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(vars))
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    MenuItem updated = objectMapper.readValue(body, MenuItem.class);
    assertEquals(2.00, updated.getCostPrice(), 0.0001);

    MenuItem fromDb = menuItemRepository.findById(item.getId()).orElseThrow();
    assertEquals(2.00, fromDb.getCostPrice(), 0.0001);
  }

  @WithMockUser
  @Test
  void getMinPrice_priceAtMinimumMeetsMargin() throws Exception {
    item.setCostPrice(2.00);
    item.setPrice(new BigDecimal("5.00"));
    menuItemRepository.save(item);

    // minPrice = 2.00 / 0.40 = 5.00 — exactly at the margin boundary
    String body = mockMvc.perform(
        MockMvcRequestBuilders.get("/menu/" + item.getId() + "/minPrice")
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    double minPrice = Double.parseDouble(body);
    assertEquals(5.00, minPrice, 0.0001);
    assertTrue(item.getPrice().compareTo(BigDecimal.valueOf(minPrice)) >= 0);
  }

  @WithMockUser
  @Test
  void getMinPrice_fractionalCostPrice_calculatesCorrectly() throws Exception {
    item.setCostPrice(2.50);
    menuItemRepository.save(item);

    String body = mockMvc.perform(
        MockMvcRequestBuilders.get("/menu/" + item.getId() + "/minPrice")
            .accept(MediaType.APPLICATION_JSON)
    )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    double minPrice = Double.parseDouble(body);
    // 2.50 / 0.40 = 6.25
    assertEquals(6.25, minPrice, 0.0001);
  }
}