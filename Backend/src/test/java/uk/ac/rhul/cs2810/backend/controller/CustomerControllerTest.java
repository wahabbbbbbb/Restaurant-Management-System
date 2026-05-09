package uk.ac.rhul.cs2810.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import com.fasterxml.jackson.databind.ObjectMapper;
import uk.ac.rhul.cs2810.backend.model.Customer;
import uk.ac.rhul.cs2810.backend.model.Table;
import uk.ac.rhul.cs2810.backend.repository.CustomerRepository;
import uk.ac.rhul.cs2810.backend.repository.TableRepository;

/**
 * Test Class for CustomerController.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
public class CustomerControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private TableRepository tableRepository;

  Customer customer;
  Table table;

  @BeforeEach
  void beforeEach() {
    table = new Table();
    table.setId(1L);
    table = tableRepository.save(table);

    customer = new Customer();
    customer.setId(20);
    customer.setTableId(1);
    customer = customerRepository.save(customer);
  }

  @WithMockUser
  @Test
  void callWaiterTest() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("id", Long.toString(customer.getId()));



    String responseBody = mockMvc
        .perform(MockMvcRequestBuilders.post("/customer/call-waiter")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params)).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();


    long tableId = Long.parseLong(responseBody);
    assertEquals(1, tableId);

  }

}
