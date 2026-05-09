package uk.ac.rhul.cs2810.backend.controller;

import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.stripe.model.ChargeCollection;
import com.stripe.model.checkout.Session;
import com.stripe.param.ChargeListParams;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;
import uk.ac.rhul.cs2810.backend.service.StripeCheckoutService;

/**
 * The CheckoutController handles Stripe checkout creation and validation.
 */
@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

  private static final Logger logger = LoggerFactory.getLogger(CheckoutController.class);
  @Autowired
  private StripeCheckoutService checkoutService;
  @Autowired
  private CustomerOrderRepository orderRepository;
  @Value("${app.frontend.path}")
  private String frontendPath;
  @Value("${app.allowlist}")
  private String allowList;
  @Value("${app.allowlist.enabled}")
  private boolean allowListStatus;

  /**
   * If app.allowlist.status == true it checks whether the supplied origin is valid. Creates a
   * checkout session
   *
   * @param body Request body containing orderId
   * @return Returns an HTTP response with a Stripe checkout session or a failure message.
   */

  @PostMapping("/create-session")
  public ResponseEntity<?> createCheckoutSession(@RequestBody Map<String, String> body) {
    try {
      CustomerOrder order = orderRepository.findById(Long.valueOf(body.get("orderId")))
          .orElseThrow(() -> new RuntimeException("Order not found"));

      String origin = body.get("origin");

      if (origin == null) {
        return ResponseEntity.badRequest().body("Missing return URL");
      }
      //    if (!validateUrl.CheckOrigin(origin)) {
      //        return ResponseEntity.badRequest().body("Requested return address is not allowed");
      //      }

      String successUrl =
          origin + frontendPath + "/Stripe/complete.html?session_id={CHECKOUT_SESSION_ID}";
      String cancelUrl =
          origin + frontendPath + "/Stripe/cancel.html?session_id={CHECKOUT_SESSION_ID}";
      String returnUrl =
          origin + frontendPath + "/Stripe/return.html?session_id={CHECKOUT_SESSION_ID}";

      Session session = checkoutService.createCheckoutSession(order, returnUrl);

      Map<String, String> response = new HashMap<>();
      response.put("sessionId", session.getId());
      response.put("clientSecret", session.getClientSecret());
      logger.info("Order {} created with Checkout Session: {}", order.getId(), session.getId());

      return ResponseEntity.ok(response);
    } catch (StripeException e) {
      return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Receives the success redirect from stripe.
   *
   * @param sessionId A Stripe session ID.
   * @return Returns an HTTP response indicating order placement success or failure.
   */
  @GetMapping("/order-success")
  public ResponseEntity<?> orderSuccess(@RequestParam String sessionId) {
    try {
      Session session = Session.retrieve(sessionId);

      if ("paid".equals(session.getPaymentStatus())) {
        Long orderId = Long.parseLong(session.getMetadata().get("orderId"));
        CustomerOrder order = orderRepository.findById(orderId).orElseThrow();
        order.setPaid(true);
        orderRepository.save(order);

        logger.info("Order ID {} Completed successfully with Session ID: {}, total paid: {}",
             orderId, session.getId(), session.getAmountTotal() / 100);
        return ResponseEntity.ok(Map.of("status", "success"));
      }

      return ResponseEntity.status(400).body(Map.of("error", "Payment not completed"));
    } catch (StripeException e) {
      return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
    }
  }

  /**
   * Retrieves a session from stripe via ID, Gets payment status and customer email from session. If
   * paid, fetches associated payment intent, then fetches associated charge. Gets receipt URL from
   * charge and adds to response.
   *
   * @param sessionId The user's checkout session ID used during payment.
   * @return Map containing Payment Status, Email and Receipt URL
   */
  @GetMapping("/session-status")
  public ResponseEntity<Map<String, Object>> sessionStatus(
       @RequestParam("session_id") String sessionId) {

    try {

      // Retrieve the session from Stripe
      Session session = Session.retrieve(sessionId);

      // Build the response
      Map<String, Object> response = new HashMap<>();
      response.put("status", session.getPaymentStatus());

      // Add customer details
      Map<String, Object> customerDetails = new HashMap<>();
      if (session.getCustomerDetails() != null) {
        customerDetails.put("email", session.getCustomerDetails().getEmail());
        customerDetails.put("name", session.getCustomerDetails().getName());
      }
      response.put("customer_details", customerDetails);

      if (session.getPaymentStatus().equals("paid")) {
        try {
          ChargeCollection charges = Charge.list(
              ChargeListParams.builder()
              .setPaymentIntent(session.getPaymentIntent())
              .build()
          );

          if (!charges.getData().isEmpty()) {
            Charge charge = charges.getData().get(0);
            response.put("receipt_url", charge.getReceiptUrl());
          }
        } catch (Exception e) {
          logger.info("Error retrieving user receipt_url for session: {}", session.getId());
          throw new RuntimeException(e);

        }
      }

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      Map<String, Object> error = new HashMap<>();
      error.put("error", e.getMessage());
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
  }
}