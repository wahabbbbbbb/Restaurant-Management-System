package uk.ac.rhul.cs2810.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static uk.ac.rhul.cs2810.backend.model.Status.ACKNOWLEDGED;
import static uk.ac.rhul.cs2810.backend.model.Status.CANCELED;
import static uk.ac.rhul.cs2810.backend.model.Status.CLOSED;
import static uk.ac.rhul.cs2810.backend.model.Status.CONFIRMED;
import static uk.ac.rhul.cs2810.backend.model.Status.DELIVERED;
import static uk.ac.rhul.cs2810.backend.model.Status.ERROR;
import static uk.ac.rhul.cs2810.backend.model.Status.PENDING;
import static uk.ac.rhul.cs2810.backend.model.Status.PREPARED;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.context.WebApplicationContext;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.model.Table;
import uk.ac.rhul.cs2810.backend.model.Waiter;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;
import uk.ac.rhul.cs2810.backend.repository.OrderItemRepository;
import uk.ac.rhul.cs2810.backend.repository.TableRepository;
import uk.ac.rhul.cs2810.backend.repository.WaiterRepository;

/**
 * Integration tests for OrderController endpoints.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
public class OrderControllerTest {

  private MockMvc mockMvc;

  @Autowired
  private WebApplicationContext webApplicationContext;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private CustomerOrderRepository customerOrderRepository;

//  @Autowired
//  private OrderItemRepository orderItemRepository;

  @Autowired
  private WaiterRepository waiterRepository;

  @Autowired
  private TableRepository tableRepository;

  private Waiter waiter;
  private CustomerOrder customerOrder;

  /**
   * Sets up fresh waiter and order data before each test.
   */
  @BeforeEach
  void beforeEach() {
    mockMvc = webAppContextSetup(webApplicationContext).build();

//    orderItemRepository.deleteAll();
    customerOrderRepository.deleteAll();
    waiterRepository.deleteAll();
    tableRepository.deleteAll();

    final long waiterId = ThreadLocalRandom.current().nextInt(10000, 1000000);

    waiter = new Waiter();
    waiter.setId(waiterId);
    waiter.setFirstName("Manny");
    waiter.setLastName("Hertz");
    waiter.setUsername("Her" + waiterId);
    waiter.setEmail("her" + waiterId + "@email.net");

    customerOrder = new CustomerOrder();
    customerOrder.setTimePlaced(LocalDateTime.now());
    customerOrder.setTotal(new BigDecimal("50"));
    customerOrder.setPaid(false);
    customerOrder.setStatus(ERROR);
    customerOrder.setTimeDelivered(LocalDateTime.now());

    waiter = waiterRepository.save(waiter);
    customerOrder = customerOrderRepository.save(customerOrder);
  }

  /**
   * Tests creating an order with a table id.
   */
  @Test
  void createOrderTest() throws Exception {
    Table table = new Table();
    table.setId(12345L);
    tableRepository.save(table);

    Map<String, String> params = new HashMap<>();
    params.put("paid", "false");
    params.put("total", "22.5");
    params.put("table_id", "12345");

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/create")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    CustomerOrder created = objectMapper.readValue(
        action.getResponse().getContentAsString(), CustomerOrder.class);

    assertEquals(PENDING, created.getStatus());
    assertFalse(created.isPaid());
    assertEquals(new BigDecimal("22.5"), created.getTotal());
    assertEquals(12345L, created.getTable().getId());
  }

  /**
   * Tests creating an order without table id still works.
   */
  @Test
  void createOrderWithoutTableTest() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("paid", "true");
    params.put("total", "11.0");

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/create")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    CustomerOrder created = objectMapper.readValue(
        action.getResponse().getContentAsString(), CustomerOrder.class);

    assertEquals(PENDING, created.getStatus());
    assertEquals(true, created.isPaid());
    assertEquals(new BigDecimal("11.0"), created.getTotal());
    assertNull(created.getTable());
  }

  /**
   * Tests that confirming an order updates its status to CONFIRMED.
   */
  @Test
  void confirmOrderTest() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("order_id", String.valueOf(customerOrder.getId()));
    params.put("status_confirmed", "CONFIRMED");
    params.put("waiter_id", String.valueOf(waiter.getId()));

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/confirmOrder")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final Waiter savedWaiter = waiterRepository.findById(waiter.getId()).orElseThrow();
    final CustomerOrder order =
        customerOrderRepository.findById(customerOrder.getId()).orElseThrow();

    assertEquals(customerOrder.getId(), order.getId());
    assertEquals(CONFIRMED, order.getStatus());
    assertEquals(savedWaiter.getId(), order.getWaiter().getId());
  }

  /**
   * Tests confirming an order with a missing waiter still confirms it.
   */
  @Test
  void confirmOrderWithoutExistingWaiterTest() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("order_id", String.valueOf(customerOrder.getId()));
    params.put("status_confirmed", "CONFIRMED");
    params.put("waiter_id", "99999999");

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/confirmOrder")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder order =
        customerOrderRepository.findById(customerOrder.getId()).orElseThrow();

    assertEquals(CONFIRMED, order.getStatus());
    assertNull(order.getWaiter());
  }

  /**
   * Tests that kitchen accepting an order updates its status to ACKNOWLEDGED.
   */
  @Test
  void kitchenAcceptOrderTest() throws Exception {
    customerOrder.setStatus(CONFIRMED);
    customerOrder = customerOrderRepository.save(customerOrder);

    Map<String, String> params = new HashMap<>();
    params.put("order_id", String.valueOf(customerOrder.getId()));
    params.put("status_acknowledged", "ACKNOWLEDGED");

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/kitchen/accept")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder order =
        customerOrderRepository.findById(customerOrder.getId()).orElseThrow();
    assertEquals(ACKNOWLEDGED, order.getStatus());
  }

  /**
   * Tests that kitchen rejecting an order updates its status to CANCELED.
   */
  @Test
  void kitchenRejectOrderTest() throws Exception {
    customerOrder.setStatus(CONFIRMED);
    customerOrder.setTimeDelivered(null);
    customerOrder = customerOrderRepository.save(customerOrder);

    Map<String, String> params = new HashMap<>();
    params.put("order_id", String.valueOf(customerOrder.getId()));
    params.put("status_canceled", "CANCELED");

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/kitchen/reject")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder order =
        customerOrderRepository.findById(customerOrder.getId()).orElseThrow();
    assertEquals(CANCELED, order.getStatus());
    assertEquals(false, order.getTimeDelivered() == null);
  }

  /**
   * Tests that kitchen marking an order ready updates its status to PREPARED.
   */
  @Test
  void kitchenReadyOrderTest() throws Exception {
    customerOrder.setStatus(ACKNOWLEDGED);
    customerOrder = customerOrderRepository.save(customerOrder);

    Map<String, String> params = new HashMap<>();
    params.put("order_id", String.valueOf(customerOrder.getId()));
    params.put("status_prepared", "PREPARED");

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/kitchen/ready")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder order =
        customerOrderRepository.findById(customerOrder.getId()).orElseThrow();
    assertEquals(PREPARED, order.getStatus());
  }

  /**
   * Tests that confirming delivery updates the order status to DELIVERED.
   */
  @Test
  void confirmDeliveryTest() throws Exception {
    customerOrder.setWaiter(waiter);
    customerOrder.setStatus(PREPARED);
    customerOrder = customerOrderRepository.save(customerOrder);

    Map<String, String> params = new HashMap<>();
    params.put("order_id", String.valueOf(customerOrder.getId()));
    params.put("status_delivered", "DELIVERED");

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/confirmDelivery")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder order =
        customerOrderRepository.findById(customerOrder.getId()).orElseThrow();
    assertEquals(customerOrder.getId(), order.getId());
    assertEquals(DELIVERED, order.getStatus());
    assertEquals(waiter.getId(), order.getWaiter().getId());
  }

  /**
   * Tests that cancelling an order updates the order status to CANCELED.
   */
  @Test
  void cancelOrderTest() throws Exception {
    customerOrder.setStatus(PENDING);
    customerOrder = customerOrderRepository.save(customerOrder);

    Map<String, String> params = new HashMap<>();
    params.put("order_id", String.valueOf(customerOrder.getId()));
    params.put("status_canceled", "CANCELED");

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/cancelOrder")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder order =
        customerOrderRepository.findById(customerOrder.getId()).orElseThrow();
    assertEquals(CANCELED, order.getStatus());
  }

  /**
   * Tests marking an order as paid.
   */
  @Test
  void markPaidTest() throws Exception {
    customerOrder.setPaid(false);
    customerOrder = customerOrderRepository.save(customerOrder);

    Map<String, String> params = new HashMap<>();
    params.put("order_id", String.valueOf(customerOrder.getId()));

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/markPaid")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    CustomerOrder order =
        customerOrderRepository.findById(customerOrder.getId()).orElseThrow();
    assertEquals(true, order.isPaid());
  }

  /**
   * Tests marking an order as unpaid.
   */
  @Test
  void markUnpaidTest() throws Exception {
    customerOrder.setPaid(true);
    customerOrder = customerOrderRepository.save(customerOrder);

    Map<String, String> params = new HashMap<>();
    params.put("order_id", String.valueOf(customerOrder.getId()));

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/markUnpaid")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    CustomerOrder order =
        customerOrderRepository.findById(customerOrder.getId()).orElseThrow();
    assertEquals(false, order.isPaid());
  }

  /**
   * Tests getting payment orders returns delivered or closed unpaid orders.
   */
  @Test
  void getPaymentOrdersTest() throws Exception {
    customerOrder.setStatus(DELIVERED);
    customerOrder.setPaid(false);
    customerOrder = customerOrderRepository.save(customerOrder);

    CustomerOrder order2 = new CustomerOrder();
    order2.setStatus(CLOSED);
    order2.setPaid(false);
    order2.setTotal(new BigDecimal(12));
    order2.setTimePlaced(LocalDateTime.now());
    order2 = customerOrderRepository.save(order2);

    CustomerOrder order3 = new CustomerOrder();
    order3.setStatus(DELIVERED);
    order3.setPaid(true);
    order3.setTotal(new BigDecimal(8));
    order3.setTimePlaced(LocalDateTime.now());
    customerOrderRepository.save(order3);

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/orders/payments")
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    CustomerOrder[] orders = objectMapper.readValue(
        action.getResponse().getContentAsString(), CustomerOrder[].class);

    assertEquals(2, orders.length);
  }

  /**
   * Tests getting orders filtered by status.
   */
  @Test
  void getOrdersByStatusTest() throws Exception {
    customerOrder.setStatus(PENDING);
    customerOrder = customerOrderRepository.save(customerOrder);

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/orders/byStatus")
            .param("status", "PENDING")
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder[] orders = objectMapper.readValue(
        action.getResponse().getContentAsString(), CustomerOrder[].class);

    assertEquals(1, orders.length);
    assertEquals(PENDING, orders[0].getStatus());
  }

  /**
   * Tests getting current orders.
   */
  @Test
  void getCurrentOrdersTest() throws Exception {
    customerOrder.setStatus(CONFIRMED);
    customerOrder = customerOrderRepository.save(customerOrder);

    final CustomerOrder order2 = new CustomerOrder();
    order2.setStatus(ACKNOWLEDGED);
    order2.setTimePlaced(LocalDateTime.now());
    order2.setPaid(false);
    order2.setTotal(new BigDecimal("10.0"));
    customerOrderRepository.save(order2);

    final CustomerOrder order3 = new CustomerOrder();
    order3.setStatus(PREPARED);
    order3.setTimePlaced(LocalDateTime.now());
    order3.setPaid(false);
    order3.setTotal(new BigDecimal("20.0"));
    customerOrderRepository.save(order3);

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/orders/current")
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder[] orders = objectMapper.readValue(
        action.getResponse().getContentAsString(), CustomerOrder[].class);

    assertEquals(3, orders.length);
  }

  /**
   * Tests getting previous orders.
   */
  @Test
  void getPreviousOrdersTest() throws Exception {
    customerOrder.setStatus(DELIVERED);
    customerOrder = customerOrderRepository.save(customerOrder);

    final CustomerOrder order2 = new CustomerOrder();
    order2.setStatus(CANCELED);
    order2.setTimePlaced(LocalDateTime.now());
    order2.setPaid(false);
    order2.setTotal(new BigDecimal("10.0"));
    customerOrderRepository.save(order2);

    final CustomerOrder order3 = new CustomerOrder();
    order3.setStatus(CLOSED);
    order3.setTimePlaced(LocalDateTime.now());
    order3.setPaid(true);
    order3.setTotal(new BigDecimal("20.0"));
    customerOrderRepository.save(order3);

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/orders/previous")
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder[] orders = objectMapper.readValue(
        action.getResponse().getContentAsString(), CustomerOrder[].class);

    assertEquals(3, orders.length);
  }

  /**
   * Tests getting kitchen incoming orders.
   */
  @Test
  void getKitchenIncomingOrdersTest() throws Exception {
    customerOrder.setStatus(CONFIRMED);
    customerOrder = customerOrderRepository.save(customerOrder);

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/orders/kitchen/incoming")
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder[] orders = objectMapper.readValue(
        action.getResponse().getContentAsString(), CustomerOrder[].class);

    assertEquals(1, orders.length);
    assertEquals(CONFIRMED, orders[0].getStatus());
  }

  /**
   * Tests getting kitchen preparing orders.
   */
  @Test
  void getKitchenPreparingOrdersTest() throws Exception {
    customerOrder.setStatus(ACKNOWLEDGED);
    customerOrder = customerOrderRepository.save(customerOrder);

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/orders/kitchen/preparing")
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder[] orders = objectMapper.readValue(
        action.getResponse().getContentAsString(), CustomerOrder[].class);

    assertEquals(1, orders.length);
    assertEquals(ACKNOWLEDGED, orders[0].getStatus());
  }

  /**
   * Tests getting kitchen previous orders.
   */
  @Test
  void getKitchenPreviousOrdersTest() throws Exception {
    customerOrder.setStatus(CANCELED);
    customerOrder = customerOrderRepository.save(customerOrder);

    CustomerOrder order2 = new CustomerOrder();
    order2.setStatus(DELIVERED);
    order2.setTimePlaced(LocalDateTime.now());
    order2.setPaid(false);
    order2.setTotal(new BigDecimal("20.0"));
    customerOrderRepository.save(order2);

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/orders/kitchen/previous")
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder[] orders = objectMapper.readValue(
        action.getResponse().getContentAsString(), CustomerOrder[].class);

    assertEquals(2, orders.length);
  }

  /**
   * Tests that returning the time placed returns the correct timestamp.
   */
  @Test
  void returnTimePlacedTest() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("order_id", String.valueOf(customerOrder.getId()));

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/returnTimePlaced")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final LocalDateTime time = objectMapper.readValue(
        action.getResponse().getContentAsString(), LocalDateTime.class);
    final CustomerOrder order =
        customerOrderRepository.findById(customerOrder.getId()).orElseThrow();
    assertEquals(order.getTimePlaced(), time);
  }

  /**
   * Tests that returning the time delivered returns the correct timestamp.
   */
  @Test
  void returnTimeDeliveredTest() throws Exception {
    Map<String, String> params = new HashMap<>();
    params.put("order_id", String.valueOf(customerOrder.getId()));

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/returnTimeDelivered")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final LocalDateTime time = objectMapper.readValue(
        action.getResponse().getContentAsString(), LocalDateTime.class);
    final CustomerOrder order =
        customerOrderRepository.findById(customerOrder.getId()).orElseThrow();
    assertEquals(order.getTimeDelivered(), time);
  }

  /**
   * Tests that returning time delivered for an order with no delivery time returns no content.
   */
  @Test
  void returnTimeDeliveredNullTest() throws Exception {
    CustomerOrder customerOrder2 = new CustomerOrder();
    customerOrder2.setStatus(PENDING);
    customerOrder2.setTimePlaced(LocalDateTime.now());
    customerOrder2.setPaid(false);
    customerOrder2.setTotal(new BigDecimal("0"));
    customerOrder2 = customerOrderRepository.save(customerOrder2);

    Map<String, String> params = new HashMap<>();
    params.put("order_id", String.valueOf(customerOrder2.getId()));

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.post("/orders/returnTimeDelivered")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params))
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.NO_CONTENT.value(), action.getResponse().getStatus());

    final CustomerOrder order2 =
        customerOrderRepository.findById(customerOrder2.getId()).orElseThrow();
    assertNull(order2.getTimeDelivered());
  }

  /**
   * Tests that getting orders by table returns only orders for that table.
   */
  @Test
  void getOrdersByTableTest() throws Exception {
    final long tableId = System.currentTimeMillis() % 100000;

    Table table = new Table();
    table.setId(tableId);
    table = tableRepository.save(table);

    customerOrder.setStatus(PENDING);
    customerOrder.setTable(table);
    customerOrder = customerOrderRepository.save(customerOrder);

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/orders/byTable/" + tableId)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder[] orders = objectMapper.readValue(
        action.getResponse().getContentAsString(), CustomerOrder[].class);

    assertEquals(1, orders.length);
    assertEquals(customerOrder.getId(), orders[0].getId());
  }

  /**
   * Tests that getting orders by table with no orders returns an empty list.
   */
  @Test
  void getOrdersByTableNoOrdersReturnsEmptyList() throws Exception {
    final long tableId = (System.currentTimeMillis() % 100000) + 1;

    Table table = new Table();
    table.setId(tableId);
    tableRepository.save(table);

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/orders/byTable/" + tableId)
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    final CustomerOrder[] orders = objectMapper.readValue(
        action.getResponse().getContentAsString(), CustomerOrder[].class);

    assertEquals(0, orders.length);
  }

  /**
   * Tests getting a single order by id.
   */
  @Test
  void getOrderByIdTest() throws Exception {
    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/orders/" + customerOrder.getId())
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    CustomerOrder returned = objectMapper.readValue(
        action.getResponse().getContentAsString(), CustomerOrder.class);

    assertEquals(customerOrder.getId(), returned.getId());
  }

  /**
   * Tests getting a missing order by id returns 404.
   */
  @Test
  void getOrderByIdNotFoundTest() throws Exception {
    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders.get("/orders/999999999")
            .accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.NOT_FOUND.value(), action.getResponse().getStatus());
  }
}