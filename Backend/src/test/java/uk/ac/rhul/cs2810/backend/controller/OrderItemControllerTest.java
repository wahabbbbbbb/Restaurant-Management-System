package uk.ac.rhul.cs2810.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.model.MenuItem;
import uk.ac.rhul.cs2810.backend.model.OrderItem;
import uk.ac.rhul.cs2810.backend.model.Status;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;
import uk.ac.rhul.cs2810.backend.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.backend.repository.OrderItemRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
public class OrderItemControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private MenuItemRepository menuItemRepository;

  @Autowired
  private CustomerOrderRepository customerOrderRepository;

  @Autowired
  private OrderItemRepository orderItemRepository;

  MenuItem menuItem;
  CustomerOrder customerOrder;
  OrderItem orderItem;

  @BeforeEach
  void beforeEach() {
    orderItemRepository.deleteAll();
    customerOrderRepository.deleteAll();
    menuItemRepository.deleteAll();

    menuItem = new MenuItem();
    menuItem.setName("Burger");
    menuItem.setDescription("Test burger");
    menuItem.setPrice(new BigDecimal("9.99"));
    menuItem.setTags(List.of("Main"));
    menuItem.setUnits(10);
    menuItem.setPreparingTime(5.0);
    menuItem.setCalories(500);
    menuItem.setImage("resources/burger.jpg");
    menuItem.setIsAvailable(true);

    customerOrder = new CustomerOrder();
    customerOrder.setStatus(Status.PENDING);
    customerOrder.setTimePlaced(LocalDateTime.now());
    customerOrder.setPaid(false);
    customerOrder.setTotal(new BigDecimal("0.0"));

    menuItem = menuItemRepository.save(menuItem);
    customerOrder = customerOrderRepository.save(customerOrder);

    orderItem = new OrderItem();
    orderItem.setItem(menuItem);
    orderItem.setQuantity(2);
    orderItem.setRequest("");
    orderItem.setOrder(customerOrder);
    orderItem = orderItemRepository.save(orderItem);
  }

  @Test
  void createOrderItemTest() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("menu_id", String.valueOf(menuItem.getId()));
    params.put("order_id", String.valueOf(customerOrder.getId()));
    params.put("quantity", "3");

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/order_item/create")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    OrderItem created = objectMapper.readValue(
        action.getResponse().getContentAsString(), OrderItem.class);

    assertEquals(3, created.getQuantity());
    assertEquals(menuItem.getId(), created.getItem().getId());
  }

  @Test
  void getOrderItemsByOrderTest() throws Exception {
    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/order_item/byOrder/" + customerOrder.getId())
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    List<OrderItem> items = objectMapper.readValue(
        action.getResponse().getContentAsString(),
        new TypeReference<List<OrderItem>>() {});

    assertEquals(1, items.size());
    assertEquals(orderItem.getId(), items.get(0).getId());
  }

  @Test
  void updateQuantityTest() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("order_item_id", String.valueOf(orderItem.getId()));
    params.put("quantity", "5");

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/order_item/updateQuantity")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    OrderItem updated = orderItemRepository.findById(orderItem.getId()).orElseThrow();
    assertEquals(5, updated.getQuantity());
  }

  @Test
  void updateQuantityToZeroDeletesItemTest() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("order_item_id", String.valueOf(orderItem.getId()));
    params.put("quantity", "0");

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/order_item/updateQuantity")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.NO_CONTENT.value(), action.getResponse().getStatus());
    assertEquals(false, orderItemRepository.findById(orderItem.getId()).isPresent());
  }

  @Test
  void deleteOrderItemTest() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("order_item_id", String.valueOf(orderItem.getId()));

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/order_item/delete")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.NO_CONTENT.value(), action.getResponse().getStatus());
    assertEquals(false, orderItemRepository.findById(orderItem.getId()).isPresent());
  }
}