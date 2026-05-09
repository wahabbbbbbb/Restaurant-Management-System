package uk.ac.rhul.cs2810.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Ensures an ObjectMapper bean is available in the application context.
 */
@Configuration
public class JacksonConfig {

  /**
   * Provides a configured {@code ObjectMapper} bean for JSON serialization and deserialization.
   * The returned {@code ObjectMapper} automatically registers all available modules.
   *
   * @return a configured {@code ObjectMapper} instance
   */
  @Bean
  public ObjectMapper objectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.findAndRegisterModules();
    return mapper;
  }
}
