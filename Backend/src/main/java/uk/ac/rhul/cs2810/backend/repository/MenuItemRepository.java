package uk.ac.rhul.cs2810.backend.repository;

import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.backend.model.MenuItem;

/**
 * Repository interface for performing CRUD operations on {@link MenuItem}
 * entities.
 */
public interface MenuItemRepository extends CrudRepository<MenuItem, Long> {
}
