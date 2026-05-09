package uk.ac.rhul.cs2810.backend.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.model.KitchenService;
import uk.ac.rhul.cs2810.backend.model.Status;
import uk.ac.rhul.cs2810.backend.repository.CustomerOrderRepository;

/**
 * REST controller for kitchen service operations.
 */
@RestController
@RequestMapping("/kitchen")
public class KitchenServiceController {

  private final KitchenService kitchenService;
  private final CustomerOrderRepository orderRepository;

  public KitchenServiceController(KitchenService kitchenService,
          CustomerOrderRepository orderRepository) {
    this.kitchenService = kitchenService;
    this.orderRepository = orderRepository;
  }
  
  /**
   * Provides endpoint for kitchen frontend, to get order details.
   * The details are OrderID, items and status.
   *
   * @return the list of CustomerOrders (Containing the info)
   */
  @GetMapping("/pending")
  public List<CustomerOrder> getPendingOrders() {
    return kitchenService.getPendingOrders();
  }
  
  /**
   * Provides endpoint for kitchen frontend, to confirm/reject an order.
   *
   * @param id is the orderId
   * @param action is the action performed by the frontend
   * @return true if we confirm/reject order, false otherwise
   */
  @PutMapping("/{id}/confirm")
  public boolean confirmOrRejectOrder(@PathVariable Long id, 
          @RequestParam("action") String action) {
    CustomerOrder order = orderRepository.findById(id).orElse(null);

    if (order == null) {
      return false;
    }

    if ("confirm".equalsIgnoreCase(action)) {
      return kitchenService.confirmOrder(order);
    } else if ("reject".equalsIgnoreCase(action)) {
      order.setStatus(Status.CANCELED);
      orderRepository.save(order);
      return true;
    }

    return false;
  }
  
  /**
   * Provides endpoint for kitchen frontend, to prepare an order.
   *
   * @param id is the orderId
   */
  @PutMapping("/{id}/ready")
  public void orderReady(@PathVariable Long id) {
    CustomerOrder order = orderRepository.findById(id).orElse(null);

    if (order != null) {
      kitchenService.orderReady(order);
    }
  }
}