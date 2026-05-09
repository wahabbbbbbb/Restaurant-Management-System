package uk.ac.rhul.cs2810.backend.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class VatRateTest {

  @Test
  void VatRateSettersTest() {

    LocalDateTime t = LocalDateTime.now();

    VatRate vat = new VatRate();
    assertNotNull(vat.getUpdatedAt());
    assertNull(vat.getId());
    vat.setCategory("slop");
    vat.setDescription("VAT Rate");
    vat.setUpdatedAt(t);
    vat.setId(5L);
    BigDecimal num = new BigDecimal("0.2");
    vat.setRate(num);

    assertEquals(t, vat.getUpdatedAt());
    assertEquals("slop", vat.getCategory());
    assertEquals("VAT Rate", vat.getDescription());
    assertEquals(5L, vat.getId());
    assertNotNull(vat.getUpdatedAt());
    assertNotNull(vat.getCreatedAt());
    assertEquals(num, vat.getRate());
  }

  @Test
  void VatRateNullTest() {

    LocalDateTime t = LocalDateTime.now();

    VatRate vat = new VatRate();

      Exception categoryEx = assertThrows(NullPointerException.class, () -> {
        vat.setCategory(null);
      });
    assertEquals("Cannot set category to null", categoryEx.getMessage());

    Exception rateEx = assertThrows(NullPointerException.class, () -> {
      vat.setRate(null);
    });
    assertEquals("VAT rate cannot be set to null", rateEx.getMessage());

    Exception updatedEx = assertThrows(NullPointerException.class, () -> {
      vat.setUpdatedAt(null);
    });
    assertEquals("Last time updated cannot be set to null", updatedEx.getMessage());

    Exception idEx = assertThrows(NullPointerException.class, () -> {
      vat.setId(null);
    });
    assertEquals("ID cannot be null", idEx.getMessage());
  }

}
