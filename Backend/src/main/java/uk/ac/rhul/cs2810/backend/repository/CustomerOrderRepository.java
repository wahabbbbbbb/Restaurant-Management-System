package uk.ac.rhul.cs2810.backend.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.backend.model.CustomerOrder;
import uk.ac.rhul.cs2810.backend.model.Status;

/**
 * Repository interface for performing CRUD operations on
 * Customer Orders.
 */
public interface CustomerOrderRepository extends CrudRepository<CustomerOrder, Long> {

  List<CustomerOrder> findByStatus(Status status);

}
