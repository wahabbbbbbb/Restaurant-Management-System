package uk.ac.rhul.cs2810.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * VAT rates for applicable items.
 *
 *
 */
@Entity
public class VatRate {

  private static final Logger logger = LoggerFactory.getLogger(VatRate.class);

  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  @Column(nullable = false, unique = true, length = 50)
  private String category;

  @Column(nullable = false, precision = 5, scale = 4)
  private BigDecimal rate;

  @Column(length = 255)
  private String description;

  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @Column(nullable = false)
  private LocalDateTime updatedAt;

  /**
   * Constructor for VatRate; defaults createdAt and updatedAt to LocalDateTime.now().
   */
  public VatRate() {
    LocalDateTime t = LocalDateTime.now();
    this.createdAt = t;
    this.updatedAt = t;
  }

  /**
   * Constructor for VatRate. Sets time created and updated as LocalDateTime.now().
   * Outputs a detailed log.
   *
   * @param category Category of VAT.
   * @param rate The rate of VAT for a given category (0.xx).
   * @param description A description of the VAT and its use case.
   */
  public VatRate(String category, BigDecimal rate, String description) {
    this.category = category;
    this.rate = rate;
    this.createdAt = LocalDateTime.now();
    this.updatedAt = LocalDateTime.now();
    this.description = description;
    logger.info("Creating VatRate {}: category={}, rate={}, description={}", this.id,
        category, rate, description);
  }

  public Long getId() {
    return id;
  }

  /**
   * Changes the ID of VatRate, logs the change and then sets lastUpdated.
   *
   * @param id The id of VatRate.
   */
  public void setId(Long id) {
    if (id == null) {
      throw new NullPointerException("ID cannot be null");
    }
    Long old = this.id;
    this.id = id;
    logger.info("Changed VatRate ID from: {} to: {} for category: {}", old, id, this.category);
    this.setUpdatedAt(LocalDateTime.now());
  }

  public String getCategory() {
    return category;
  }

  /**
   * Sets the VAT category.
   *
   * @param category A VAT category.
   */
  public void setCategory(String category) {
    if (category == null) {
      throw new NullPointerException("Cannot set category to null");
    }
    String old = this.category;
    this.category = category;
    logger.info("Changed VatRate of ID: {} from category: {} to: {}", this.id, old, category);
    this.setUpdatedAt(LocalDateTime.now());
  }

  public BigDecimal getRate() {
    return rate;
  }

  /**
   * Sets the VAT rate if rate != null, then logs the change and sets updatedAt.
   *
   * @param rate Rate of VAT (0.x).
   */
  public void setRate(BigDecimal rate) {
    if (rate == null) {
      throw new NullPointerException("VAT rate cannot be set to null");
    }
    BigDecimal old = this.rate;
    this.rate = rate;
    logger.info("Changing VatRate of ID: {} from: {} to: {}", this.id, old, rate);
    this.setUpdatedAt(LocalDateTime.now());
  }

  public String getDescription() {
    return description;
  }

  /**
   * Updates description, logs the change and sets last timeUpdatedAt.
   *
   * @param description A string describing details of the VAT rate.
   */
  public void setDescription(String description) {
    String old = this.description;
    this.description = description;
    logger.info("Changing VatRate of ID: {} from: {} to: {}", this.id, old, description);
    this.setUpdatedAt(LocalDateTime.now());
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  /**
   * Checks if updatedAt is null or before CreatedAt, then updates UpdatedAt.
   *
   * @param updatedAt The last time this VatRate was updated. Defaults to time of creation.
   */
  public void setUpdatedAt(LocalDateTime updatedAt) {
    if (updatedAt == null) {
      throw new NullPointerException("Last time updated cannot be set to null");
    }
    if (!updatedAt.isAfter(this.getCreatedAt())) {
      this.updatedAt = updatedAt;
    }
  }
}