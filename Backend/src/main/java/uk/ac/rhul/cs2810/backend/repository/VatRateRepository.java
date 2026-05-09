package uk.ac.rhul.cs2810.backend.repository;

import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.backend.model.VatRate;

/**
 * CrudRepository interface for VatRate.
 */
public interface VatRateRepository extends CrudRepository<VatRate, Long> {
  Optional<VatRate> findByCategory(String category);
}