package uk.ac.rhul.cs2810.backend.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.backend.model.Waiter;

/**
 * Extends CrudRepository for Waiter.
 */
public interface WaiterRepository extends CrudRepository<Waiter, Long> {

  List<Waiter> findAll();

  /**
   * Returns only waiters who are currently logged in.
   *
   * @return list of online waiters
   */
  List<Waiter> findByIsOnlineTrue();
}