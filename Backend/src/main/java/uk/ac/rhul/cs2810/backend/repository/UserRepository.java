package uk.ac.rhul.cs2810.backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.rhul.cs2810.backend.model.User;

/**
 * Repository interface for User entity database operations.
 */
public interface UserRepository extends JpaRepository<User, Long> {

  /**
   * Finds a user by their username.
   *
   * @param username the username to search for
   * @return the matching User, or null if not found
   */
  User findByUsername(String username);

  /**
   * Finds a user by their email address.
   *
   * @param email the email to search for
   * @return the matching User, or null if not found
   */
  User findByEmail(String email);

  /**
   * Finds all users with a given role.
   *
   * @param role the role to filter by
   * @return list of matching users
   */
  List<User> findByRole(String role);
}