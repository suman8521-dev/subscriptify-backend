/*
 * Copyright © 2025 Guzloo Technologies
 * All rights reserved.
 */
package com.suman.backend.controller;

import com.suman.backend.service.pdf.PDFService;

import java.io.ByteArrayOutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/pdf")
public class PDFController {

  private final PDFService pdfService;

  public PDFController(PDFService pdfService) {
    this.pdfService = pdfService;
  }

  @PostMapping("/convert-to-docx")
  public ResponseEntity<byte[]> convertToDocx(@RequestParam("file") MultipartFile file) {
    try {
      // Convert PDF to DOCX
      ByteArrayOutputStream docxOut = pdfService.convertToDocx(file);

      // Create download file name based on original PDF name
      String originalName = file.getOriginalFilename();
      if (originalName == null) originalName = "document.pdf";

      // Replace .pdf with .docx
      String docxName = originalName.replaceAll("(?i)\\.pdf$", ".docx");

      // Encode filename for browser compatibility
      String encodedName = URLEncoder.encode(docxName, StandardCharsets.UTF_8);

      // Build response with Content-Disposition header
      return ResponseEntity.ok()
          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedName + "\"")
          .contentType(MediaType.APPLICATION_OCTET_STREAM)
          .body(docxOut.toByteArray());

    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.internalServerError().build();
    }
  }

  /** PDF → Extract Text */
  @PostMapping("/extract-text")
  public ResponseEntity<String> extractText(@RequestParam("file") MultipartFile file) {
    try {
      String text = pdfService.extractText(file);
      return ResponseEntity.ok(text);
    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.internalServerError().body("Failed to extract text");
    }
  }

  @PostMapping("/merge")
  public ResponseEntity<byte[]> mergePDFs(@RequestParam("files") List<MultipartFile> files) {
    try {
      // Call service method
      ByteArrayOutputStream mergedOut = pdfService.mergePDFs(files);

      // Prepare response for browser download
      return ResponseEntity.ok()
          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"merged.pdf\"")
          .contentType(MediaType.APPLICATION_PDF)
          .body(mergedOut.toByteArray());

    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.internalServerError().build();
    }
  }

  @PostMapping("/split")
  public ResponseEntity<List<byte[]>> splitPDF(@RequestParam("file") MultipartFile file) {
    try {
      List<ByteArrayOutputStream> pagesOut = pdfService.splitPDF(file);
      List<byte[]> pages = new ArrayList<>();
      for (ByteArrayOutputStream out : pagesOut) {
        pages.add(out.toByteArray());
      }
      return ResponseEntity.ok(pages); // Returns all pages as byte arrays
    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.internalServerError().build();
    }
  }

  @PostMapping("/extract-text-page")
  public ResponseEntity<String> extractTextFromPage(
      @RequestParam("file") MultipartFile file, @RequestParam("page") int pageNumber) {
    try {
      String text = pdfService.extractTextFromPage(file, pageNumber);
      return ResponseEntity.ok(text);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(e.getMessage());
    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.internalServerError().body("Failed to extract text");
    }
  }

  @PostMapping("/convert")
  public ResponseEntity<byte[]> convertImagesToPDF(
      @RequestParam("images") List<MultipartFile> images) {
    try {
      ByteArrayOutputStream pdfOut = pdfService.convertImagesToPDF(images);

      String fileName = "converted.pdf";
      String encodedName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);

      return ResponseEntity.ok()
          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedName + "\"")
          .contentType(MediaType.APPLICATION_PDF)
          .body(pdfOut.toByteArray());

    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.internalServerError().build();
    }
  }

  @PostMapping("/encrypt")
  public ResponseEntity<byte[]> encryptPDF(
      @RequestParam("file") MultipartFile file, @RequestParam("password") String password) {
    try {
      ByteArrayOutputStream encryptedPDF = pdfService.encryptPDF(file, password);
      String originalName = file.getOriginalFilename();
      if (originalName == null) originalName = "document.pdf";
      String fileName = originalName.replaceAll("(?i)\\.pdf$", "_encrypted.pdf");
      String encodedName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);

      return ResponseEntity.ok()
          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedName + "\"")
          .contentType(MediaType.APPLICATION_PDF)
          .body(encryptedPDF.toByteArray());

    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.internalServerError().build();
    }
  }

  /** 2️⃣ Get PDF page count */
  @PostMapping("/page-count")
  public ResponseEntity<Integer> getPageCount(@RequestParam("file") MultipartFile file) {
    try {
      int pageCount = pdfService.getPageCount(file);
      return ResponseEntity.ok(pageCount);
    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.internalServerError().build();
    }
  }

  @PostMapping("/protect")
  public ResponseEntity<byte[]> protectPDF(@RequestParam("file") MultipartFile file) {
    try {
      ByteArrayOutputStream protectedPDF = pdfService.protectPDF(file);
      String originalName = file.getOriginalFilename();
      if (originalName == null) originalName = "document.pdf";
      String fileName = originalName.replaceAll("(?i)\\.pdf$", "_protected.pdf");
      String encodedName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);

      return ResponseEntity.ok()
          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedName + "\"")
          .contentType(MediaType.APPLICATION_PDF)
          .body(protectedPDF.toByteArray());

    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.internalServerError().build();
    }
  }

  @PostMapping("/add")
  public ResponseEntity<byte[]> addWatermark(
      @RequestParam("file") MultipartFile file, @RequestParam("text") String watermarkText) {
    try {
      ByteArrayOutputStream watermarkedPDF = pdfService.addWatermark(file, watermarkText);

      String originalName = file.getOriginalFilename();
      if (originalName == null) originalName = "document.pdf";
      String fileName = originalName.replaceAll("(?i)\\.pdf$", "_watermarked.pdf");
      String encodedName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);

      return ResponseEntity.ok()
          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedName + "\"")
          .contentType(MediaType.APPLICATION_PDF)
          .body(watermarkedPDF.toByteArray());

    } catch (Exception e) {
      e.printStackTrace();
      return ResponseEntity.internalServerError().build();
    }
  }
}
