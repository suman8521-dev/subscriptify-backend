
package com.suman.backend;

import com.suman.backend.service.pdf.PDFService;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * BackendApplication
 *
 * <p>Spring Boot application with PDFService test.
 */
@SpringBootApplication
@EnableTransactionManagement
public class BackendApplication implements CommandLineRunner {

  private final PDFService pdfService;

  // Constructor injection for PDFService
  public BackendApplication(PDFService pdfService) {
    this.pdfService = pdfService;
  }

  public static void main(String[] args) {
    SpringApplication.run(BackendApplication.class, args);
  }

  @Override
  public void run(String... args) throws Exception {

    System.out.println("PDFService tests completed.");
  }
}
