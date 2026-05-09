package uk.ac.rhul.cs2810.backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.backend.model.PendingStaff;

/**
 * Repository for pending staff registrations.
 */
public interface PendingStaffRepository extends CrudRepository<PendingStaff, Long> {

  /**
   * Finds a pending staff entry by email.
   *
   * @param email the email to search for
   * @return the matching entry if found
   */
  Optional<PendingStaff> findByEmail(String email);

  /**
   * Returns all pending staff entries.
   *
   * @return list of all pending staff
   */
  List<PendingStaff> findAll();
}