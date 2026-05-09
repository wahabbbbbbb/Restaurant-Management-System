package uk.ac.rhul.cs2810.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.rhul.cs2810.backend.model.VatRate;
import uk.ac.rhul.cs2810.backend.repository.VatRateRepository;


@SpringBootTest
@Transactional
public class VatRateServiceTest {

  @Autowired
  private VatRateService vatRateService;

  @Autowired
  private VatRateRepository vrep;

  @BeforeEach
  void setUp() {
    vrep.deleteAll();
    VatRate rate = new VatRate("standard", new BigDecimal("0.2"), "normal rate");
    vrep.save(rate);
    vatRateService.loadRates();
  }

  @Test
  void calculateGrossPriceTest() {

    LocalDateTime t = LocalDateTime.now();

    VatRate vat = new VatRate();
    vat.setCategory("slop");
    vat.setDescription("VAT Rate");
    vat.setId(5L);

    BigDecimal net = new BigDecimal(100);
    BigDecimal expected = new BigDecimal("120.0");
    assertEquals(expected, vatRateService.
      calculateGrossPrice(net));

  }

  @Test
  void calculateVatPayableTest() {
    BigDecimal net = new BigDecimal(100);
    BigDecimal expected = new BigDecimal("20.0");

    assertEquals(expected, vatRateService.calculateVatPayable(net));
  }
}
