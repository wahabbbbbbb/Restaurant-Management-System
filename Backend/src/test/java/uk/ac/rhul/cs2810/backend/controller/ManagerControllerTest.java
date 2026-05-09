package uk.ac.rhul.cs2810.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import uk.ac.rhul.cs2810.backend.model.Alert;
import uk.ac.rhul.cs2810.backend.model.AlertStatus;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.model.MenuItem;
import uk.ac.rhul.cs2810.backend.model.Status;
import uk.ac.rhul.cs2810.backend.model.Table;
import uk.ac.rhul.cs2810.backend.model.Waiter;
import uk.ac.rhul.cs2810.backend.repository.AlertRepository;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;
import uk.ac.rhul.cs2810.backend.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.backend.repository.OrderItemRepository;
import uk.ac.rhul.cs2810.backend.repository.TableRepository;
import uk.ac.rhul.cs2810.backend.repository.WaiterRepository;

/**
 * Integration tests for ManagerController endpoints.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
public class ManagerControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private TableRepository tableRepository;

  @Autowired
  private WaiterRepository waiterRepository;

  @Autowired
  private CustomerOrderRepository orderRepository;

  @Autowired
  private AlertRepository alertRepository;

  @Autowired
  private MenuItemRepository menuItemRepository;

  @Autowired
  private OrderItemRepository orderItemRepository;

  private Table table;
  private Waiter waiter;
  private CustomerOrder order;
  private Alert alert;
  private MenuItem menuItem;

  @BeforeEach
  void beforeEach() {
    alertRepository.deleteAll();
    orderItemRepository.deleteAll();
    orderRepository.deleteAll();
    tableRepository.deleteAll();
    waiterRepository.deleteAll();
    menuItemRepository.deleteAll();

    waiter = new Waiter();
    waiter.setId(88001L);
    waiter.setFirstName("Test");
    waiter.setLastName("Waiter");
    waiter.setUsername("testwaiter88001");
    waiter.setEmail("testwaiter88001@test.com");
    waiter.setOnline(true);
    waiter = waiterRepository.save(waiter);

    table = new Table();
    table.setId(88001L);
    table.setWaiter(waiter);
    table = tableRepository.save(table);

    order = new CustomerOrder();
    order.setStatus(Status.PENDING);
    order.setTotal(new BigDecimal("20.00"));
    order.setPaid(false);
    order.setTable(table);
    order = orderRepository.save(order);

    alert = new Alert(table.getId(), AlertStatus.URGENT.name(), System.currentTimeMillis());
    alert.setSource("CUSTOMER");
    alert.setMessage("Customer requested help");
    alert.setAssignedWaiterId(waiter.getId());
    alert.setShared(false);
    alert = alertRepository.save(alert);

    menuItem = new MenuItem();
    menuItem.setName("Tacos");
    menuItem.setDescription("Street tacos");
    menuItem.setPrice(new BigDecimal("8.50"));
    menuItem.setUnits(5);
    menuItem.setIsAvailable(true);
    menuItem.setPreparingTime(10.0);
    menuItem.setCalories(400);
    menuItem.setTags(List.of("Main"));
    menuItem = menuItemRepository.save(menuItem);
  }

  @WithMockUser
  @Test
  void getTableStatuses_returnsOkAndContainsTable() throws Exception {
    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/tables")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn();

    List<Map<String, Object>> body = objectMapper.readValue(
        result.getResponse().getContentAsString(),
        new TypeReference<List<Map<String, Object>>>() {});

    assertTrue(body.size() > 0);

    Map<String, Object> tableEntry = body.stream()
        .filter(t -> ((Number) t.get("tableId")).longValue() == table.getId())
        .findFirst()
        .orElse(null);

    assertNotNull(tableEntry);
    assertEquals(waiter.getId(), ((Number) tableEntry.get("waiterId")).longValue());
    assertEquals("Test Waiter", tableEntry.get("waiterName"));
  }

  @WithMockUser
  @Test
  void getTableStatuses_tableWithAlert_hasAlertIsTrue() throws Exception {
    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/tables")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn();

    List<Map<String, Object>> body = objectMapper.readValue(
        result.getResponse().getContentAsString(),
        new TypeReference<List<Map<String, Object>>>() {});

    Map<String, Object> tableEntry = body.stream()
        .filter(t -> ((Number) t.get("tableId")).longValue() == table.getId())
        .findFirst()
        .orElse(null);

    assertNotNull(tableEntry);
    assertTrue((Boolean) tableEntry.get("hasAlert"));
  }

  @WithMockUser
  @Test
  void getTableStatuses_tableWithActiveOrder_activeOrdersNotEmpty() throws Exception {
    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/tables")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn();

    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());

    JsonNode tableNode = null;
    for (JsonNode node : body) {
      if (node.get("tableId").asLong() == table.getId()) {
        tableNode = node;
        break;
      }
    }

    assertNotNull(tableNode);
    assertEquals(1, tableNode.get("activeOrders").size());
    assertEquals(order.getId(), tableNode.get("activeOrders").get(0).get("orderId").asLong());
  }

  @WithMockUser
  @Test
  void getOrderPipeline_returnsOkAndContainsPendingOrder() throws Exception {
    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/orders")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn();

    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());

    assertTrue(body.has("pending"));
    assertTrue(body.has("confirmed"));
    assertTrue(body.has("inKitchen"));
    assertTrue(body.has("ready"));
    assertTrue(body.has("delivered"));
    assertTrue(body.has("canceled"));
    assertTrue(body.has("totalActiveOrders"));
    assertEquals(1, body.get("pending").size());
    assertEquals(order.getId(), body.get("pending").get(0).get("orderId").asLong());
  }

  @WithMockUser
  @Test
  void getOrderPipeline_totalActiveOrders_excludesDelivered() throws Exception {
    CustomerOrder delivered = new CustomerOrder();
    delivered.setStatus(Status.DELIVERED);
    delivered.setTotal(new BigDecimal("15.00"));
    delivered.setPaid(true);
    orderRepository.save(delivered);

    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/orders")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn();

    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());

    assertEquals(1, body.get("totalActiveOrders").asInt());
  }

  @WithMockUser
  @Test
  void getServiceRequests_returnsOkAndContainsAlert() throws Exception {
    String responseBody = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/service-requests")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    JsonNode body = objectMapper.readTree(responseBody);

    assertEquals(1, body.size());
    assertEquals(alert.getId(), body.get(0).get("alertId").asLong());
    assertEquals(table.getId(), body.get(0).get("tableId").asLong());
    assertEquals("CUSTOMER", body.get(0).get("source").asText());
    assertEquals("Customer requested help", body.get(0).get("message").asText());
  }

  @WithMockUser
  @Test
  void getServiceRequests_resolvedAlertNotIncluded() throws Exception {
    Alert resolved = new Alert(table.getId(), AlertStatus.RESOLVED.name(), System.currentTimeMillis());
    resolved.setSource("CUSTOMER");
    resolved.setMessage("Already handled");
    alertRepository.save(resolved);

    String responseBody = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/service-requests")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    JsonNode body = objectMapper.readTree(responseBody);

    assertEquals(1, body.size());
    assertEquals(alert.getId(), body.get(0).get("alertId").asLong());
  }

  @WithMockUser
  @Test
  void getServiceRequests_noAlerts_returnsEmptyList() throws Exception {
    alertRepository.deleteAll();

    String responseBody = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/service-requests")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    JsonNode body = objectMapper.readTree(responseBody);

    assertEquals(0, body.size());
  }

  @WithMockUser
  @Test
  void getStock_returnsOkAndContainsItem() throws Exception {
    String responseBody = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/stock")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    JsonNode body = objectMapper.readTree(responseBody);

    assertEquals(1, body.size());
    assertEquals("Tacos", body.get(0).get("name").asText());
    assertEquals(5, body.get(0).get("units").asInt());
    assertEquals("LOW", body.get(0).get("stockStatus").asText());
  }

  @WithMockUser
  @Test
  void getStock_zeroUnits_stockStatusIsOut() throws Exception {
    menuItem.setUnits(0);
    menuItemRepository.save(menuItem);

    String responseBody = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/stock")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    JsonNode body = objectMapper.readTree(responseBody);

    assertEquals("OUT", body.get(0).get("stockStatus").asText());
  }

  @WithMockUser
  @Test
  void getStock_elevenUnits_stockStatusIsOk() throws Exception {
    menuItem.setUnits(11);
    menuItemRepository.save(menuItem);

    String responseBody = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/stock")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    JsonNode body = objectMapper.readTree(responseBody);

    assertEquals("OK", body.get(0).get("stockStatus").asText());
  }

  @WithMockUser
  @Test
  void getStock_outItemsSortedBeforeLowItems() throws Exception {
    MenuItem outItem = new MenuItem();
    outItem.setName("Sold Out Item");
    outItem.setPrice(new BigDecimal("5.0"));
    outItem.setUnits(0);
    outItem.setIsAvailable(false);
    outItem.setPreparingTime(5.0);
    outItem.setCalories(0);
    menuItemRepository.save(outItem);

    String responseBody = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/stock")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    JsonNode body = objectMapper.readTree(responseBody);

    assertEquals("OUT", body.get(0).get("stockStatus").asText());
    assertEquals("LOW", body.get(1).get("stockStatus").asText());
  }

  @WithMockUser
  @Test
  void getOverview_returnsOkAndAllFourSections() throws Exception {
    String responseBody = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/overview")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    JsonNode body = objectMapper.readTree(responseBody);

    assertTrue(body.has("tables"));
    assertTrue(body.has("orders"));
    assertTrue(body.has("serviceRequests"));
    assertTrue(body.has("stock"));
  }

  @WithMockUser
  @Test
  void getOverview_stockMatchesStockEndpoint() throws Exception {
    String overviewBody = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/overview")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    String stockBody = mockMvc.perform(
        MockMvcRequestBuilders.get("/manager/stock")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    JsonNode overview = objectMapper.readTree(overviewBody);
    JsonNode stock = objectMapper.readTree(stockBody);

    assertEquals(stock.size(), overview.get("stock").size());
    assertEquals(stock.get(0).get("name").asText(), overview.get("stock").get(0).get("name").asText());
  }
}