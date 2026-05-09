package uk.ac.rhul.cs2810.backend.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.backend.model.OrderItem;

/**
 * Repository interface for performing CRUD operations on OrderItem.
 */
public interface OrderItemRepository extends CrudRepository<OrderItem, Long> {
  List<OrderItem> findByOrderId(Long orderId);
}