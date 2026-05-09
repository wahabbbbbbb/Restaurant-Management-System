package uk.ac.rhul.cs2810.backend.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.backend.model.Customer;
import uk.ac.rhul.cs2810.backend.repository.CustomerRepository;

/**
 * REST controller for Customer operations.
 */
@RestController
public class CustomerController {

  private final CustomerRepository customerRepository;

  /**
   * Constructor for CustomerController.
   *
   * @param customerRepository Accesses CrudRepo for Customer class
   */
  public CustomerController(CustomerRepository customerRepository) {
    this.customerRepository = customerRepository;
  }

  /**
   * Allows the Customer to call a waiter to their table.
   *
   * @param params a map containing customer fields
   * @return the tableId where help is needed
   */
  @PostMapping(value = "/customer/call-waiter")
  public long callWaiter(@RequestBody Map<String, String> params) {
    Customer customer = customerRepository.findById(Long.valueOf(params.get("id"))).orElseThrow();
    return customer.callWaiter();
  }


}
