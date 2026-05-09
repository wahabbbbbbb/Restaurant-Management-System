package uk.ac.rhul.cs2810.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * REST configuration for CORS mappings.
 */
@Configuration
public class RestConfig {

  /**
   * Configures CORS settings for REST end points.
   *
   * @return a WebMvcConfigurer with CORS mappings applied
   */
  @Bean
  public WebMvcConfigurer corsConfigurer() {
    return new WebMvcConfigurer() {

      @Override
      public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/menu")
            .allowedOrigins("*")
            .allowedMethods("GET", "OPTIONS");

        registry.addMapping("/menuItem/**")
            .allowedOrigins("*")
            .allowedMethods("POST", "GET", "OPTIONS");

        registry.addMapping("/orders/**")
            .allowedOrigins("*")
            .allowedMethods("POST", "GET", "OPTIONS");

        registry.addMapping("/order_item/**")
          .allowedOrigins("*")
            .allowedMethods("POST", "GET", "OPTIONS");

        registry.addMapping("/api/**")
          .allowedOrigins("*")
            .allowedMethods("POST", "GET", "OPTIONS");
      }
    };
  }
}