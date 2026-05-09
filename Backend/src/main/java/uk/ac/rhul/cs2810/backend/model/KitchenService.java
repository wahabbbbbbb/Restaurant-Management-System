package uk.ac.rhul.cs2810.backend.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;
import uk.ac.rhul.cs2810.backend.repository.MenuItemRepository;

/**
 * Represents kitchen team jobs, handles order confirmation logic and preparing
 * orders. Before notifying waiters (To be done yet)
 */
@Service
public class KitchenService {

  private final CustomerOrderRepository orderRepository;
  private final MenuItemRepository menuItemRepository;

  /**
   * Initialises the repositories to allow access to DB by methods in the class.
   *
   * @param menuItemRepository repository for MenuItem entity
   * @param orderRepository    repository for CustomerOrder entity
   */
  public KitchenService(MenuItemRepository menuItemRepository,
          CustomerOrderRepository orderRepository) {
    this.menuItemRepository = menuItemRepository;
    this.orderRepository = orderRepository;
  }

  /**
   * Confirms a customer order by checking the database to ensure that all items
   * in the order are in stock. If any item is unavailable or does not exist in
   * the database, the order is declined and its status is not updated.
   *
   * @param order a CustomerOrder containing OrderItem objects
   * @return true if all items are available and the order is confirmed, false
   *         otherwise
   */
  public boolean confirmOrder(CustomerOrder order) {
    try {
      for (OrderItem orderItem : order.getItems()) {
        Long id = orderItem.getItem().getId();
        int requestedQuantity = orderItem.getQuantity();

        MenuItem itemFromDb = menuItemRepository.findById(id).orElse(null);

        if (itemFromDb == null) {
          System.out.println("No item found with id: " + id);
          return false;
        }

        if (itemFromDb.getUnits() < requestedQuantity) {
          return false;
        }
      }

      order.setKitchenConfirmed(Status.ACKNOWLEDGED);
      orderRepository.save(order);
      
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Simulates the preparation of an order by the kitchen. Each OrderItem in the
   * order is processed and stock is reduced. Once all items are prepared, the
   * order status is updated.
   *
   * @param order the confirmed CustomerOrder
   */
  public void orderReady(CustomerOrder order) {
    
    LocalDateTime timePrepStarted = LocalDateTime.now(); // tracking preparing time of order
    
    for (OrderItem orderItem : order.getItems()) {
      MenuItem menuItem = menuItemRepository.findById(orderItem.getItem().getId()).orElse(null);

      if (menuItem != null) {
        int remainingUnits = menuItem.getUnits() - orderItem.getQuantity();
        menuItem.setUnits(remainingUnits);
        menuItemRepository.save(menuItem);

        double preparingTime = menuItem.getPreparingTime();
        
        // tracks current time elapsed since preparing this order
        long timeElapsed = Duration.between(timePrepStarted,
                LocalDateTime.now()).toMinutes();
        
        if (timeElapsed >= 15) { // 15 minutes 
          preparingTime = preparingTime / 2; // preparingTime is halved for remaining items
        } // to help prevent really long waiting times for large orders

        try {
          // convert preparingTime to milliseconds
          long sleepMillis = (long) (preparingTime * 60 * 1000);
          Thread.sleep(sleepMillis);
        } catch (InterruptedException ex) {
          System.out.println("Unable to do the waiting time!");
        }
      }
    }

    order.setStatus(Status.PREPARED);
    
    orderRepository.save(order);
    
    // TODO: notify waiter here
    Waiter waiter = order.getWaiter();
    if (waiter != null) { // if waiter exists
      System.out.println(waiter.getFirstName() + ": Order " + order.getId() + " is ready!");
    }
  }

  /**
   * Returns all orders waiting for kitchen confirmation.
   *
   * @return list of CustomerOrder with status CONFIRMED
   */
  public List<CustomerOrder> getPendingOrders() {
    return orderRepository.findByStatus(Status.CONFIRMED);
  }
}