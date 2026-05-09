package uk.ac.rhul.cs2810.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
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
import uk.ac.rhul.cs2810.backend.model.Table;
import uk.ac.rhul.cs2810.backend.model.Waiter;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;
import uk.ac.rhul.cs2810.backend.repository.CustomerRepository;
import uk.ac.rhul.cs2810.backend.repository.OrderItemRepository;
import uk.ac.rhul.cs2810.backend.repository.TableRepository;
import uk.ac.rhul.cs2810.backend.repository.WaiterRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class TableControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private TableRepository tableRepository;

  @Autowired
  private WaiterRepository waiterRepository;

  @Autowired
  private CustomerOrderRepository customerOrderRepository;

  @Autowired
  private OrderItemRepository orderItemRepository;

  @Autowired
  private CustomerRepository customerRepository;

  private Table table;
  private Waiter waiter;

  /**
   * Executes this method before each test.
   */
  @BeforeEach
  void beforeEach() {
    orderItemRepository.deleteAll();
    customerOrderRepository.deleteAll();
    customerRepository.deleteAll();
    tableRepository.deleteAll();
    waiterRepository.deleteAll();

    long uniqueId = System.currentTimeMillis() % 100000;

    waiter = new Waiter();
    waiter.setId(uniqueId);
    waiter.setFirstName("Manny");
    waiter.setLastName("Hertz");
    waiter.setUsername("Her92");
    waiter.setEmail("example@example.com");
    waiter.setOnline(true);
    waiter = waiterRepository.save(waiter);

    table = new Table();
    table.setId(uniqueId);
    table = tableRepository.save(table);
  }

  @WithMockUser
  @Test
  void updateTable_ok_returns200() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("id", table.getId().toString());
    params.put("waiterId", Long.toString(waiter.getId()));

    String responseBody = mockMvc.perform(
        MockMvcRequestBuilders.post("/table/update")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    JsonNode updated = objectMapper.readTree(responseBody);
    Table fromDb = tableRepository.findById(table.getId()).orElseThrow();

    assertEquals(table.getId(), updated.get("id").asLong());
    assertEquals(waiter.getId(), updated.get("waiter").get("id").asLong());
    assertEquals(waiter.getId(), fromDb.getWaiter().getId());
  }

  @WithMockUser
  @Test
  void updateTable_missingId_returnsServerError() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("id", "999");
    params.put("waiterId", Long.toString(waiter.getId()));

    mockMvc.perform(
        MockMvcRequestBuilders.post("/table/update")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().is5xxServerError());
  }

  @WithMockUser
  @Test
  void updateTable_missingWaiter_returnsServerError() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("id", table.getId().toString());
    params.put("waiterId", "999");

    mockMvc.perform(
        MockMvcRequestBuilders.post("/table/update")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().is5xxServerError());
  }

  @WithMockUser
  @Test
  void getTable_exists_returns200() throws Exception {
    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.get("/table/" + table.getId())
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn();

    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
    assertEquals(table.getId(), body.get("id").asLong());
  }

  @WithMockUser
  @Test
  void getTable_notFound_returns404() throws Exception {
    mockMvc.perform(
        MockMvcRequestBuilders.get("/table/999999")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
  }

  @WithMockUser
  @Test
  void getAllWaiters_returnsOnlineWaiters() throws Exception {
    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.get("/waiters")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn();

    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
    assertEquals(1, body.size());
    assertEquals(waiter.getId(), body.get(0).get("id").asLong());
  }

  @WithMockUser
  @Test
  void getAllWaiters_noOnlineWaiters_returnsEmptyList() throws Exception {
    waiter.setOnline(false);
    waiterRepository.save(waiter);

    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.get("/waiters")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn();

    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
    assertEquals(0, body.size());
  }

  @WithMockUser
  @Test
  void getWaiterById_exists_returns200() throws Exception {
    MvcResult result = mockMvc.perform(
        MockMvcRequestBuilders.get("/waiters/" + waiter.getId())
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn();

    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
    assertEquals(waiter.getId(), body.get("id").asLong());
    assertEquals("Her92", body.get("username").asText());
  }

  @WithMockUser
  @Test
  void getWaiterById_notFound_returns404() throws Exception {
    mockMvc.perform(
        MockMvcRequestBuilders.get("/waiters/999999")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
  }
}