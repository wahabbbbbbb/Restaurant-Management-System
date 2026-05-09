package uk.ac.rhul.cs2810.backend.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.backend.model.Alert;

/**
 * Extends CrudRepository for Alerts.
 */
public interface AlertRepository extends CrudRepository<Alert, Long> {

  /**
   * Finds all alerts with the given status.
   *
   * @param status the status being searched for
   * @return a list of alerts matching the status
   */
  List<Alert> findByStatus(String status);

  List<Alert> findByStatusOrderByCreatedAtAsc(String status);

  List<Alert> findByStatusAndAssignedWaiterIdAndSharedOrderByCreatedAtAsc(
      String status, Long assignedWaiterId, boolean shared);

  List<Alert> findByStatusAndSharedOrderByCreatedAtAsc(String status, boolean shared);

  List<Alert> findByStatusAndTableIdAndShared(String status, Long tableId, boolean shared);

  List<Alert> findByStatusAndTableIdAndAssignedWaiterIdAndShared(
      String status, Long tableId, Long assignedWaiterId, boolean shared);
}