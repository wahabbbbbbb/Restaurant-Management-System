package uk.ac.rhul.cs2810.backend.controller;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.Optional;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StripeWebhookTest {

  @Autowired MockMvc mockMvc;
  @MockitoBean
  CustomerOrderRepository orderRepository;

  @Test
  void SessionHandlingTest() throws Exception {

    Session session = mock(Session.class);
    when(session.getPaymentStatus()).thenReturn("paid");
    when(session.getMetadata()).thenReturn(Map.of("orderId", "12"));


    EventDataObjectDeserializer deserializer = mock(EventDataObjectDeserializer.class);
    when(deserializer.getObject()).thenReturn(Optional.of(session));


    Event event = mock(Event.class);
    when(event.getType()).thenReturn("checkout.session.completed");
    when(event.getDataObjectDeserializer()).thenReturn(deserializer);

    try (MockedStatic<Webhook> ws = mockStatic(Webhook.class)) {
      ws.when(() -> Webhook.constructEvent(any(String.class), any(String.class), any(String.class)))
        .thenReturn(event);


      CustomerOrder order = new CustomerOrder();
      order.setId(12L);
      order.setPaid(false);
      when(orderRepository.findById(12L)).thenReturn(Optional.of(order));
      when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(inv -> inv.getArgument(0));


      mockMvc.perform(post("/api/webhooks/stripe")
          .contentType(MediaType.APPLICATION_JSON)
          .header("Stripe-Signature", "sig-header")
          .content("{\"fake\":\"payload\"}"))
        .andExpect(status().isOk());


      verify(orderRepository).findById(12L);
      verify(orderRepository).save(argThat(CustomerOrder::isPaid));
    }
  }

  @Test
  void InvalidSignatureTest() throws Exception {
    try (MockedStatic<Webhook> ws = mockStatic(Webhook.class)) {
      SignatureVerificationException sigEx = mock(SignatureVerificationException.class);
      ws.when(() -> Webhook.constructEvent(any(String.class), any(String.class), any(String.class)))
        .thenThrow(sigEx);

      mockMvc.perform(post("/api/webhooks/stripe")
          .contentType(MediaType.APPLICATION_JSON)
          .header("Stripe-Signature", "bad-sig")
          .content("{\"dummy\":\"payload\"}"))
        .andExpect(status().isBadRequest());

      verifyNoInteractions(orderRepository);
    }
  }
}
