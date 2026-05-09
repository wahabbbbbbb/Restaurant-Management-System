package uk.ac.rhul.cs2810.backend.config;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * The stripe config. Feeds stripe the backend secret key (apiKey).
 */
@Configuration
public class StripeConfig {
  private final String secretKey;

  /**
   * Constructor Injection. Feeds stripe the backend secret key (apiKey).
   */

  @SuppressFBWarnings(value = "ST_WRITE_TO_STATIC_FROM_INSTANCE_METHOD",
      justification = "Need to initialize third-party static Stripe.apiKey from Spring config")
  public StripeConfig(@Value("${stripe.secret.key}") String secretKey) {
    this.secretKey = secretKey;
    Stripe.apiKey = secretKey;
  }
}