package uk.ac.rhul.cs2810.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import uk.ac.rhul.cs2810.backend.model.Alert;
import uk.ac.rhul.cs2810.backend.model.Table;
import uk.ac.rhul.cs2810.backend.model.Waiter;
import uk.ac.rhul.cs2810.backend.repository.AlertRepository;
import uk.ac.rhul.cs2810.backend.repository.TableRepository;
import uk.ac.rhul.cs2810.backend.repository.WaiterRepository;

/**
 * Test Class for AlertController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
public class AlertControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private AlertRepository alertRepository;

  @Autowired
  private TableRepository tableRepository;

  @Autowired
  private WaiterRepository waiterRepository;

  @BeforeEach
  void beforeEach() {
    alertRepository.deleteAll();

    Waiter waiter = waiterRepository.findById(999L).orElseGet(() -> {
      Waiter w = new Waiter();
      w.setId(999L);
      w.setFirstName("Test");
      w.setLastName("Waiter");
      w.setUsername("testwaiter");
      w.setEmail("test@waiter.com");
      w.setOnline(true);
      return waiterRepository.save(w);
    });

    Table table = tableRepository.findById(1L).orElseGet(() -> {
      Table t = new Table();
      t.setId(1L);
      return t;
    });
    table.setWaiter(waiter);
    tableRepository.save(table);
  }

  @WithMockUser
  @Test
  void callWaiterTest() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("table", "1");

    String responseBody = mockMvc
        .perform(MockMvcRequestBuilders.post("/alerts/call-waiter")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    Alert alert = objectMapper.readValue(responseBody, Alert.class);

    assertEquals(1L, alert.getTableId());
    assertEquals("URGENT", alert.getStatus());
    assertEquals(999L, alert.getAssignedWaiterId());
    assertTrue(!alert.isShared());
  }

  @WithMockUser
  @Test
  void getMyAlertsTest() throws Exception {
    Alert alert = new Alert(1L, "URGENT", System.currentTimeMillis());
    alert.setAssignedWaiterId(999L);
    alert.setShared(false);
    alert.setSource("CUSTOMER");
    alertRepository.save(alert);

    String responseBody = mockMvc
        .perform(MockMvcRequestBuilders.get("/alerts/waiter/999/mine")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    List<Alert> alerts = objectMapper.readValue(responseBody, new TypeReference<List<Alert>>() {});

    assertEquals(1, alerts.size());
    assertEquals("URGENT", alerts.get(0).getStatus());
    assertEquals(999L, alerts.get(0).getAssignedWaiterId());
  }

  @WithMockUser
  @Test
  void createSharedWaiterAlertTest() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("table", "1");
    params.put("waiter_id", "999");
    params.put("order_id", "123");

    String responseBody = mockMvc
        .perform(MockMvcRequestBuilders.post("/alerts/waiter-request")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    Alert alert = objectMapper.readValue(responseBody, Alert.class);

    assertEquals(1L, alert.getTableId());
    assertEquals("URGENT", alert.getStatus());
    assertTrue(alert.isShared());
    assertEquals("WAITER", alert.getSource());
  }

  @WithMockUser
  @Test
  void shareAlertTest() throws Exception {
    Alert alert = new Alert(1L, "URGENT", System.currentTimeMillis());
    alert.setAssignedWaiterId(999L);
    alert.setShared(false);
    alert.setSource("CUSTOMER");
    alert = alertRepository.save(alert);

    String responseBody = mockMvc
        .perform(MockMvcRequestBuilders.patch("/alerts/" + alert.getId() + "/share")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    Alert updated = objectMapper.readValue(responseBody, Alert.class);
    assertTrue(updated.isShared());
  }

  @WithMockUser
  @Test
  void resolveAlertTest() throws Exception {
    Alert alert = new Alert(1L, "URGENT", System.currentTimeMillis());
    alert.setAssignedWaiterId(999L);
    alert.setShared(false);
    alert = alertRepository.save(alert);

    String responseBody = mockMvc
        .perform(MockMvcRequestBuilders.patch("/alerts/" + alert.getId() + "/resolve")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    Alert resolved = objectMapper.readValue(responseBody, Alert.class);

    assertEquals("RESOLVED", resolved.getStatus());

    Alert fromDb = alertRepository.findById(alert.getId()).orElseThrow();
    assertEquals("RESOLVED", fromDb.getStatus());
  }
}