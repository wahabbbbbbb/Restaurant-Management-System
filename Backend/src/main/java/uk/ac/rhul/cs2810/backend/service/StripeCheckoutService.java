package uk.ac.rhul.cs2810.backend.service;

import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.model.MenuItem;
import uk.ac.rhul.cs2810.backend.model.OrderItem;

/**
 * The stripe checkout service. Creates a checkout and adds individual line items.
 */
@Service
public class StripeCheckoutService {

  private final VatRateService vatRateService;
  @Value("${stripe.publishable.key}")
  private String publishableKey;

  /**
   * Constructor for the checkout service; takes VatRageService. Used to calculate VAT per item.
   *
   * @param vatRateService Handles VAT calculations.
   */
  public StripeCheckoutService(VatRateService vatRateService) {
    this.vatRateService = vatRateService;
  }

  /**
   * Current version of stripe doesn't support successUrl.
   *
   * @param order     The customer order.
   * @param returnUrl The return URL.
   * @return A Stripe Checkout Session containing all the items from the given order + redirect URL.
   * @throws StripeException Stripe will throw an exception if Session.create fails.
   */
  public Session createCheckoutSession(CustomerOrder order, String returnUrl)
      throws StripeException {

    List<SessionCreateParams.LineItem> lineItems = order.getItems().stream()
        .map(this::convertToLineItem)
        .collect(Collectors.toList());

    SessionCreateParams params = SessionCreateParams.builder()
        .setUiMode(SessionCreateParams.UiMode.EMBEDDED)
        .setMode(SessionCreateParams.Mode.PAYMENT)
        .setReturnUrl(returnUrl)
        .addAllLineItem(lineItems)
        .putMetadata("orderId", order.getId().toString())
        .build();

    return Session.create(params);
  }

  /**
   * Converts MenuItem price to a long and adds to LineItem. Converts prices to pennies (x100) as
   * Stripe requires prices be given as a long. Applies VAT.
   *
   * @param orderItem Individual items from an order.
   * @return A stripe LineItem built from the given orderItem.
   */
  private SessionCreateParams.LineItem convertToLineItem(OrderItem orderItem) {
    MenuItem menuItem = orderItem.getItem();
    BigDecimal grossPrice = vatRateService.calculateGrossPrice(menuItem.getPrice());
    long priceInPennies = grossPrice.multiply(BigDecimal.valueOf(100)).longValue();

    SessionCreateParams.LineItem.PriceData priceData =
        SessionCreateParams.LineItem.PriceData.builder()
        .setCurrency("gbp")
        .setProductData(
          SessionCreateParams.LineItem.PriceData.ProductData.builder()
            .setName(menuItem.getName())
            .build()
        )
        .setUnitAmount(priceInPennies)
        .build();

    return SessionCreateParams.LineItem.builder()
      .setPriceData(priceData)
      .setQuantity((long) orderItem.getQuantity())
      .build();
  }

}

