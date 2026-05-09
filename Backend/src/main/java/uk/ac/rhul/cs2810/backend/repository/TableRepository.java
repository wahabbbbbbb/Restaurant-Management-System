package uk.ac.rhul.cs2810.backend.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.backend.model.Table;
import uk.ac.rhul.cs2810.backend.model.Waiter;

/**
 * Extends CrudRepository for Table.
 */
public interface TableRepository extends CrudRepository<Table, Long> {

  /**
   * Finds all tables assigned to a given waiter.
   *
   * @param waiter the waiter to search by
   * @return list of tables assigned to that waiter
   */
  List<Table> findByWaiter(Waiter waiter);
}