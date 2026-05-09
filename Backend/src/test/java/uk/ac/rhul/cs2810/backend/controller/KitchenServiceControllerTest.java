package uk.ac.rhul.cs2810.backend.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.model.KitchenService;
import uk.ac.rhul.cs2810.backend.model.Status;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;

@ExtendWith(MockitoExtension.class)
public class KitchenServiceControllerTest {

  private MockMvc mockMvc;

  @Mock
  private KitchenService kitchenService;

  @Mock
  private CustomerOrderRepository orderRepository;

  @InjectMocks
  private KitchenServiceController controller;

  private CustomerOrder order;

  @BeforeEach
  void setup() {
    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

    order = new CustomerOrder();
    order.setId(1L);
    order.setStatus(Status.PENDING);
  }

  @Test
  void testGetPendingOrders() throws Exception {
    when(kitchenService.getPendingOrders()).thenReturn(List.of(order));

    mockMvc
        .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .get("/kitchen/pending").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(order.getId()))
        .andExpect(jsonPath("$[0].status").value(order.getStatus().toString()));

    verify(kitchenService, times(1)).getPendingOrders();
  }

  @Test
  void testConfirmOrderConfirmAction() throws Exception {
    when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
    when(kitchenService.confirmOrder(order)).thenReturn(true);

    mockMvc
        .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .put("/kitchen/{id}/confirm", order.getId()).param("action", "confirm"))
        .andExpect(status().isOk()).andExpect(content().string("true"));

    verify(kitchenService, times(1)).confirmOrder(order);
  }

  @Test
  void testConfirmOrderRejectAction() throws Exception {
    when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

    mockMvc
        .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .put("/kitchen/{id}/confirm", order.getId()).param("action", "reject"))
        .andExpect(status().isOk()).andExpect(content().string("true"));

    verify(orderRepository, times(1)).save(order);
    assert (order.getStatus() == Status.CANCELED);
  }

  @Test
  void testConfirmOrderInvalidAction() throws Exception {
    when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

    mockMvc
        .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .put("/kitchen/{id}/confirm", order.getId()).param("action", "invalid"))
        .andExpect(status().isOk()).andExpect(content().string("false"));
  }

  @Test
  void testConfirmOrderNotFound() throws Exception {
    when(orderRepository.findById(order.getId())).thenReturn(Optional.empty());

    mockMvc
        .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .put("/kitchen/{id}/confirm", order.getId()).param("action", "confirm"))
        .andExpect(status().isOk()).andExpect(content().string("false"));
  }

  @Test
  void testOrderReady() throws Exception {
    when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

    mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
        .put("/kitchen/{id}/ready", order.getId())).andExpect(status().isOk());

    verify(kitchenService, times(1)).orderReady(order);
  }
}