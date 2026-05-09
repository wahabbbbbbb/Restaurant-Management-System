package uk.ac.rhul.cs2810.backend.controller;

import com.stripe.model.Charge;
import com.stripe.model.ChargeCollection;
import com.stripe.model.checkout.Session;
import com.stripe.param.ChargeListParams;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;
import uk.ac.rhul.cs2810.backend.service.StripeCheckoutService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CheckoutControllerTest {

  @Autowired
  MockMvc mockMvc;

  @MockitoBean
  StripeCheckoutService checkoutService;

  @MockitoBean
  CustomerOrderRepository orderRepository;

  @Test
  void CreateSessionTest() throws Exception {
    CustomerOrder order = new CustomerOrder();
    order.setId(10L);
    when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

    Session stripeSession = mock(Session.class);
    when(stripeSession.getId()).thenReturn("sessionId");
    when(stripeSession.getClientSecret()).thenReturn("secret");
    when(checkoutService.createCheckoutSession(eq(order), anyString())).thenReturn(stripeSession);

    mockMvc.perform(post("/api/checkout/create-session")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"orderId\":\"10\",\"origin\":\"https://mildew.com\"}"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.sessionId").value("sessionId"))
      .andExpect(jsonPath("$.clientSecret").value("secret"));

    verify(checkoutService).createCheckoutSession(eq(order), anyString());
  }

  @Test
  void CompletedOrderTest() throws Exception {
    Session session = mock(Session.class);
    when(session.getPaymentStatus()).thenReturn("paid");
    when(session.getMetadata()).thenReturn(Map.of("orderId", "42"));
    when(session.getId()).thenReturn("sess_42");
    when(session.getAmountTotal()).thenReturn(500L);

    CustomerOrder order = new CustomerOrder();
    order.setId(42L);
    order.setPaid(false);
    when(orderRepository.findById(42L)).thenReturn(Optional.of(order));
    when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(i -> i.getArgument(0));

    try (MockedStatic<Session> sw = mockStatic(Session.class)) {
      sw.when(() -> Session.retrieve("sess_42")).thenReturn(session);

      mockMvc.perform(get("/api/checkout/order-success")
          .param("sessionId", "sess_42"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("success"));

      verify(orderRepository).findById(42L);
      verify(orderRepository).save(argThat(CustomerOrder::isPaid));
    }
  }

  @Test
  void ReturnReceiptTest() throws Exception {
    Session session = mock(Session.class);
    when(session.getPaymentStatus()).thenReturn("paid");
    when(session.getCustomerDetails()).thenReturn(null);
    when(session.getPaymentIntent()).thenReturn("pi_1");
    when(session.getId()).thenReturn("sess_a");

    Charge charge = mock(Charge.class);
    when(charge.getReceiptUrl()).thenReturn("https://stripe/receipt/1");

    ChargeCollection charges = mock(ChargeCollection.class);
    when(charges.getData()).thenReturn(List.of(charge));

    try (MockedStatic<Session> sw = mockStatic(Session.class);
      MockedStatic<Charge> cw = mockStatic(Charge.class)) {

      sw.when(() -> Session.retrieve("sess_a")).thenReturn(session);
      cw.when(() -> Charge.list(any(ChargeListParams.class))).thenReturn(charges);

      mockMvc.perform(get("/api/checkout/session-status")
          .param("session_id", "sess_a"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("paid"))
        .andExpect(jsonPath("$.receipt_url").value("https://stripe/receipt/1"));
    }
  }

  @Test
  void MissingOriginTest() throws Exception {
    CustomerOrder order = new CustomerOrder();
    order.setId(10L);
    when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

    mockMvc.perform(post("/api/checkout/create-session")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"orderId\":\"10\"}"))
      .andExpect(status().isBadRequest());
  }
}
