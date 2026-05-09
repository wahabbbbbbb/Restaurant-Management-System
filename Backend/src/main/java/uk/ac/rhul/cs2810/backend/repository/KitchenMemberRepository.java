package uk.ac.rhul.cs2810.backend.repository;

import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.backend.model.KitchenMember;

/**
 * Repository interface for KitchenMember entity. Provides basic CRUD operations automatically.
 */
public interface KitchenMemberRepository extends CrudRepository<KitchenMember, Long> {

}
