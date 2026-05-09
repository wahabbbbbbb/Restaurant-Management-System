package uk.ac.rhul.cs2810.backend.controller;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;

/**
 * Receives, validates and refers webhook notifications from stripe.
 * Will interface with the stripe CLI to facilitate sending test checkouts and payment intents.
 */
@RestController
@RequestMapping("/api/webhooks")
public class StripeWebhookController {

  @Value("${stripe.webhook.secret}")
  private String endpointSecret;

  @Autowired
  private CustomerOrderRepository orderRepository;

  /**
   * Provides a mapping for stripe and verifies checkout session completion,
   * then synchronises payment status with local server database.
   *
   * @param payload Contains session results.
   * @param sigHeader The Signature Header.
   * @return An OK response entity without a body.
   */
  @PostMapping("/stripe")
  public ResponseEntity<?> handleStripeEvent(@RequestBody String payload,
      @RequestHeader("Stripe-Signature") String sigHeader) {
    try {
      Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);

      if ("checkout.session.completed".equals(event.getType())) {
        Session session = (Session) event.getDataObjectDeserializer()
            .getObject()
            .orElse(null);

        if ("paid".equals(session.getPaymentStatus())) {
          Long orderId = Long.parseLong(session.getMetadata().get("orderId"));
          CustomerOrder order = orderRepository.findById(orderId).orElseThrow();
          order.setPaid(true);
          orderRepository.save(order);
        }
      }

      return ResponseEntity.ok().build();
    } catch (SignatureVerificationException e) {
      return ResponseEntity.status(400).build();
    }
  }
}
