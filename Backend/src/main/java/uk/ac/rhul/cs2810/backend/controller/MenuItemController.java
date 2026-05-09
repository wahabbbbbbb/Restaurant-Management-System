package uk.ac.rhul.cs2810.backend.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.backend.model.MenuItem;
import uk.ac.rhul.cs2810.backend.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.backend.repository.VatRateRepository;
import uk.ac.rhul.cs2810.backend.service.VatRateService;

/**
 * REST controller for menu item operations.
 */
@RestController
@CrossOrigin(origins = "*")
public class MenuItemController {

  private final MenuItemRepository menuItemRepository;
  private final VatRateRepository vatRateRepository;
  private final VatRateService vatRateService;

  /**
   * Constructs a MenuItemController with the given repository.
   *
   * @param menuItemRepository the repository used to access menu items
   */
  public MenuItemController(MenuItemRepository menuItemRepository, VatRateService vatRateService,
      VatRateRepository vatRateRepository) {
    this.menuItemRepository = menuItemRepository;
    this.vatRateService = vatRateService;
    this.vatRateRepository = vatRateRepository;
  }

  /**
   * Fetch all menu items from the database.
   *
   * @return all menu items stored in the database
   */
  @GetMapping("/menu")
  public Iterable<MenuItem> getMenu() {
    return menuItemRepository.findAll();
  }

  /**
   * Fetches all menu items from database and applies VAT.
   *
   * @return all menu items in database with VAT applied.
   */
  @GetMapping("/menu/vat")
  public Iterable<MenuItem> getMenuVat() {
    List<MenuItem> items = StreamSupport.stream(menuItemRepository.findAll().spliterator(), false)
        .map(item -> {
          BigDecimal net = item.getPrice();
          if (net != null) {
            item.setPrice(vatRateService.calculateGrossPrice(net));
          }
          return item;
        })
        .collect(Collectors.toList());
    return items;
  }

  /**
   * Fetch a single menu item by its id.
   *
   * @param id the menu item id
   * @return the menu item, or 404 if not found
   */
  @GetMapping("/menu/{id}")
  public ResponseEntity<MenuItem> getMenuItemById(@PathVariable Long id) {
    return menuItemRepository.findById(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  /**
   * Returns the minimum selling price required to achieve a 60% profit margin
   * for the given menu item.
   *
   * @param id the menu item id
   * @return the minimum price as a double, or 404 if the item is not found
   */
  @GetMapping("/menu/{id}/minPrice")
  public ResponseEntity<Double> getMinPrice(@PathVariable Long id) {
    return menuItemRepository.findById(id)
        .map(item -> ResponseEntity.ok(item.getMinPriceForMargin()))
        .orElse(ResponseEntity.notFound().build());
  }

  /**
   * Creates a new menu item.
   *
   * @param params a map containing the new menu item fields
   * @return the created menu item
   */
  @PostMapping("/menu/create")
  @Transactional
  public ResponseEntity<MenuItem> create(@RequestBody Map<String, String> params) {
    final MenuItem item = new MenuItem();
    item.setName(params.getOrDefault("name", "New Item"));
    item.setDescription(params.getOrDefault("description", ""));
    item.setPrice(new BigDecimal(params.getOrDefault("price", "0")));
    item.setImage(params.getOrDefault("image", ""));
    item.setTags(parseList(params.get("tags")));
    final int createUnits = Integer.parseInt(params.getOrDefault("units", "0"));
    item.setUnits(createUnits);
    item.setIsAvailable(createUnits > 0
        && Boolean.parseBoolean(params.getOrDefault("isAvailable", "true")));
    item.setPreparingTime(Double.parseDouble(params.getOrDefault("preparingTime", "0")));
    item.setCalories(Integer.parseInt(params.getOrDefault("calories", "0")));
    item.setCostPrice(Double.parseDouble(params.getOrDefault("costPrice", "0")));
    return ResponseEntity.ok(menuItemRepository.save(item));
  }

  /**
   * Updates an existing menu item.
   *
   * @param params a map containing menu item fields to update
   * @return the updated menu item
   */
  @PostMapping(value = "/menuItem/update")
  @Transactional
  public ResponseEntity<MenuItem> update(@RequestBody Map<String, String> params) {
    final long id = Long.parseLong(params.get("id"));
    final MenuItem existing = menuItemRepository.findById(id).orElseThrow();

    existing.setName(params.get("name"));
    existing.setDescription(params.get("description"));
    existing.setPrice(new BigDecimal(params.get("price")));
    existing.setImage(params.get("image"));
    existing.setTags(parseList(params.get("tags")));
    final int updatedUnits = Integer.parseInt(params.get("units"));
    existing.setUnits(updatedUnits);
    existing.setIsAvailable(updatedUnits > 0
        && Boolean.parseBoolean(params.get("isAvailable")));
    existing.setPreparingTime(Double.parseDouble(params.get("preparingTime")));
    existing.setCalories(Integer.valueOf(params.get("calories")));
    if (params.containsKey("costPrice")) {
      existing.setCostPrice(Double.parseDouble(params.get("costPrice")));
    }

    return ResponseEntity.ok(menuItemRepository.save(existing));
  }

  /**
   * Deletes a menu item by its id.
   *
   * @param id the menu item id
   * @return 200 on success, 404 if not found
   */
  @DeleteMapping("/menu/{id}")
  @Transactional
  public ResponseEntity<String> delete(@PathVariable Long id) {
    if (!menuItemRepository.existsById(id)) {
      return ResponseEntity.notFound().build();
    }
    menuItemRepository.deleteById(id);
    return ResponseEntity.ok("Deleted successfully.");
  }

  /**
   * Parses a comma-separated string into a list of strings.
   *
   * @param data the comma-separated string
   * @return a list of trimmed non-empty strings
   */
  private List<String> parseList(String data) {
    final List<String> values = new ArrayList<>();
    if (data == null || data.isBlank()) {
      return values;
    }
    for (String value : data.split(",")) {
      final String newData = value.trim();
      if (!newData.isEmpty()) {
        values.add(newData);
      }
    }
    return values;
  }
}