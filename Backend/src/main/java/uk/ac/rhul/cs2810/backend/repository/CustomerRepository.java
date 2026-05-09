package uk.ac.rhul.cs2810.backend.repository;

import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.backend.model.Customer;

/**
 * Extends CrudRepository for Customer.
 */
public interface CustomerRepository extends CrudRepository<Customer, Long> {

}
