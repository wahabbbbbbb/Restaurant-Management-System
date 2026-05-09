package uk.ac.rhul.cs2810.backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.model.MenuItem;
import uk.ac.rhul.cs2810.backend.model.OrderItem;

@ExtendWith(MockitoExtension.class)
class StripeCheckoutServiceTest {

  @Mock VatRateService vatRateService;
  @Mock Session stripeSession;

  private StripeCheckoutService service;

  @BeforeEach
  void setUp() {
    service = new StripeCheckoutService(vatRateService);
  }

  @Test
  void createCheckoutSession_buildsParamsAndCallsStripe() throws Exception {

    CustomerOrder order = new CustomerOrder();
    order.setId(1L);
    OrderItem item = new OrderItem();
    List<String> list = new ArrayList<>();
    list.add("sweet");
    MenuItem menu = new MenuItem(100L, "cheese", "yum",
      new BigDecimal("2.50"), list, "Main", 3,
      true, 50, 10.0);

    MenuItem menu2 = new MenuItem(100L, "cheese2", "yum",
      new BigDecimal("2.50"), list, "Main", 3,
      true, 50, 10.0);

    OrderItem item2 = new OrderItem();
    item.setItem(menu);
    List<OrderItem> ditems = new ArrayList<>();
    ditems.add(item);
    order.addItems(ditems);
    item2.setItem(menu2);
    List<OrderItem> ditems2 = new ArrayList<>();
    ditems2.add(item2);
    order.addItems(ditems2);

    when(vatRateService.calculateGrossPrice(new BigDecimal("2.50")))
      .thenReturn(new BigDecimal("3.00"));

    try (MockedStatic<Session> mocked = mockStatic(Session.class)) {
      final SessionCreateParams[] captured = new SessionCreateParams[1];

      mocked.when(() -> Session.create(any(SessionCreateParams.class)))
        .thenAnswer(inv -> {
          captured[0] = inv.getArgument(0);
          return stripeSession;
        });

      Session result = service.createCheckoutSession(order, "http://localhost.net");

      assertSame(stripeSession, result);
      assertNotNull(captured[0]);

      SessionCreateParams params = captured[0];
      assertEquals("1", params.getMetadata().get("orderId"));

      List<SessionCreateParams.LineItem> items = params.getLineItems();
      assertEquals(2, items.size());

      long unitAmt1 = items.get(0).getPriceData().getUnitAmount();
      assertEquals(300L, unitAmt1);

      mocked.verify(() -> Session.create(any(SessionCreateParams.class)), times(1));
    }
  }
}
