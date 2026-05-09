package uk.ac.rhul.cs2810.backend.service;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.backend.repository.VatRateRepository;

/**
 * This services handles VAT calculations and repository calls.
 */
@Service
public class VatRateService {

  private static final String DEFAULT_CATEGORY = "standard";
  private static final Logger logger = LoggerFactory.getLogger(VatRateService.class);
  @Autowired
  private final VatRateRepository vatRateRepository;
  private Map<String, BigDecimal> cachedRates;
  @Autowired
  private SecurityFilterChain securityFilterChain;

  /**
   * Constructs a VatRateService with the VatRateRepository.
   *
   * @param vatRateRepository Repository of VatRates.
   */
  public VatRateService(VatRateRepository vatRateRepository) {
    this.vatRateRepository = vatRateRepository;
  }

  /**
   * Loads VatRates into memory from the database and logs each one.
   */
  @PostConstruct
  @Transactional
  public void loadRates() {

    var allRates = vatRateRepository.findAll();
    var ratesList = StreamSupport.stream(allRates.spliterator(), false)
        .toList();
    logger.info("Found {} VAT rates in database", ratesList.size());

    logger.info("VAT Rates Loading from database:");
    this.cachedRates = new HashMap<>();
    vatRateRepository.findAll().forEach(vatRate -> {
      cachedRates.put(vatRate.getCategory(), vatRate.getRate());
      logger.info("ID: {}, Category: {}, Rate: {} ", vatRate.getId(), vatRate.getCategory(),
          vatRate.getRate());
    });
  }

  /**
   * Gets the rate for a given VAT category. If unspecified, defaults to standard.
   *
   * @param category The category of item/VAT.
   * @return The VAT rate for the requested category (0.xx).
   */
  public BigDecimal getRate(String category) {
    if (category == null || category.isBlank()) {
      logger.debug("No category specified, using default: {}", DEFAULT_CATEGORY);
      category = DEFAULT_CATEGORY;
    }

    BigDecimal rate = cachedRates.get(category);
    if (rate == null) {
      logger.debug("No rate: {}", DEFAULT_CATEGORY);
      throw new IllegalArgumentException(category + " does not have valid VAT rate");
    }
    return rate;
  }

  /**
   * Calculates the total product price including VAT (gross price).
   *
   * @param netPrice Pre-VAT value.
   * @param category The category of item/VAT.
   * @return The gross price.
   */
  public BigDecimal calculateGrossPrice(BigDecimal netPrice, String category) {
    BigDecimal rate = getRate(category);
    rate = rate.add(new BigDecimal(1));
    return netPrice.multiply(rate);
  }

  /**
   * Calculates the gross price; defaulted to when category not provided.
   *
   * @param netPrice The net product price.
   * @return Gross (VAT included) product price for the default VAT rate.
   */
  public BigDecimal calculateGrossPrice(BigDecimal netPrice) {
    return calculateGrossPrice(netPrice, DEFAULT_CATEGORY);
  }

  /**
   * Calculates how much VAT is payable for a given item.
   *
   * @param netPrice Pre-VAT value.
   * @param category The category of item/VAT.
   * @return VAT payable for that item.
   */
  public BigDecimal calculateVatPayable(BigDecimal netPrice, String category) {
    BigDecimal rate = getRate(category);
    return netPrice.multiply(rate);
  }

  /**
   * Calculates the amount of tax payable for an item; defaults to the standard rate of VAT.
   *
   * @param netPrice Net (untaxed) product price.
   * @return The amount of tax paid for a given input.
   */
  public BigDecimal calculateVatPayable(BigDecimal netPrice) {
    return calculateVatPayable(netPrice, DEFAULT_CATEGORY);
  }
}
