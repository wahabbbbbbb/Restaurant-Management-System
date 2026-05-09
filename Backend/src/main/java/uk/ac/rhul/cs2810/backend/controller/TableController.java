package uk.ac.rhul.cs2810.backend.controller;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.backend.model.Table;
import uk.ac.rhul.cs2810.backend.model.Waiter;
import uk.ac.rhul.cs2810.backend.repository.TableRepository;
import uk.ac.rhul.cs2810.backend.repository.WaiterRepository;

/**
 * REST controller for table operations.
 */
@RestController
@CrossOrigin(origins = "*")
public class TableController {

  private final TableRepository tableRepository;
  private final WaiterRepository waiterRepository;

  /**
   * Constructs a TableController with the given repositories.
   *
   * @param tableRepository  the repository used to access tables
   * @param waiterRepository the repository used to access waiters
   */
  public TableController(TableRepository tableRepository, WaiterRepository waiterRepository) {
    this.tableRepository = tableRepository;
    this.waiterRepository = waiterRepository;
  }

  /**
   * Returns a single table by its id.
   *
   * @param id the table id
   * @return the table, or 404 if not found
   */
  @GetMapping("/table/{id}")
  public ResponseEntity<Table> getTable(@PathVariable Long id) {
    return tableRepository.findById(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  /**
   * Returns all waiters that have registered and exist in the waiter table.
   *
   * @return list of all waiters
   */
  @GetMapping("/waiters")
  public ResponseEntity<List<Waiter>> getAllWaiters() {
    return ResponseEntity.ok(waiterRepository.findByIsOnlineTrue());
  }

  /**
   * Returns a single waiter by their id.
   *
   * @param id the waiter id
   * @return the waiter, or 404 if not found
   */
  @GetMapping("/waiters/{id}")
  public ResponseEntity<Waiter> getWaiterById(@PathVariable Long id) {
    return waiterRepository.findById(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  /**
   * Updates an existing table by assigning a waiter to it.
   *
   * @param params a map containing id and waiterId
   * @return the updated table
   */
  @PostMapping(value = "/table/update")
  @Transactional
  public ResponseEntity<Table> update(@RequestBody Map<String, String> params) {
    try {
      long id = Long.parseLong(params.get("id"));
      Table existing = tableRepository.findById(id).orElseThrow();

      long waiterId = Long.parseLong(params.get("waiterId"));
      Waiter waiter = waiterRepository.findById(waiterId).orElseThrow();

      existing.setWaiter(waiter);
      return ResponseEntity.ok(tableRepository.save(existing));
    } catch (NoSuchElementException e) {
      return ResponseEntity.internalServerError().build();
    }
  }
}
