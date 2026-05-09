package uk.ac.rhul.cs2810.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The default class created for Maven.
 */
@SpringBootApplication
public class BackendApplication {

  /**
  * The method to run the springboot backend.
  *
  * @param args Arguments from the commandline
  */
  public static void main(String[] args) {
    SpringApplication.run(BackendApplication.class, args);
  }
}
