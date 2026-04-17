package com.suman.backend.service.pdf;

import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.util.Matrix;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class PDFService {

    /**
     * Extract text from a PDF file.
     *
     * @param pdfFile Multipart PDF file
     * @return Extracted text
     * @throws IOException If PDF cannot be read
     */
    public String extractText(MultipartFile pdfFile) throws IOException {
        try (PDDocument document = PDDocument.load(pdfFile.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    /**
     * Convert PDF to DOCX.
     *
     * @param pdfFile Multipart PDF file
     * @return DOCX as ByteArrayOutputStream
     * @throws IOException If PDF cannot be read or DOCX cannot be written
     */
    public ByteArrayOutputStream convertToDocx(MultipartFile pdfFile) throws IOException {
        String text = extractText(pdfFile);
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XWPFParagraph paragraph = doc.createParagraph();
            paragraph.createRun().setText(text);

            doc.write(out);
            return out;
        }
    }

    /**
     * Merge multiple PDFs into a single PDF.
     *
     * @param pdfFiles List of Multipart PDF files
     * @return Merged PDF as ByteArrayOutputStream
     * @throws IOException If any PDF cannot be read
     */
    public ByteArrayOutputStream mergePDFs(List<MultipartFile> pdfFiles) throws IOException {
        PDFMergerUtility merger = new PDFMergerUtility();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        merger.setDestinationStream(out);

        for (MultipartFile file : pdfFiles) {
            merger.addSource(file.getInputStream());
        }

        merger.mergeDocuments(MemoryUsageSetting.setupMainMemoryOnly());
        return out;
    }

    /**
     * Split PDF into individual pages.
     *
     * @param pdfFile Multipart PDF file
     * @return List of ByteArrayOutputStream, each representing a single page PDF
     * @throws IOException If PDF cannot be read
     */
    public List<ByteArrayOutputStream> splitPDF(MultipartFile pdfFile) throws IOException {
        List<ByteArrayOutputStream> pages = new ArrayList<>();

        try (PDDocument document = PDDocument.load(pdfFile.getInputStream())) {
            for (PDPage page : document.getPages()) {
                try (PDDocument tempDoc = new PDDocument();
                     ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                    tempDoc.addPage(page);
                    tempDoc.save(out);
                    pages.add(out);
                }
            }
        }

        return pages;
    }

    public String extractTextFromPage(MultipartFile pdfFile, int pageNumber) throws IOException {
        try (PDDocument document = PDDocument.load(pdfFile.getInputStream())) {
            if (pageNumber < 1 || pageNumber > document.getNumberOfPages()) {
                throw new IllegalArgumentException("Invalid page number");
            }
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(pageNumber);
            stripper.setEndPage(pageNumber);
            return stripper.getText(document);
        }
    }



    public ByteArrayOutputStream convertImagesToPDF(List<MultipartFile> images) throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            for (MultipartFile imageFile : images) {
                PDImageXObject pdImage = PDImageXObject.createFromByteArray(document, imageFile.getBytes(), imageFile.getOriginalFilename());
                PDRectangle rectangle = new PDRectangle(pdImage.getWidth(), pdImage.getHeight());
                PDPage page = new PDPage(rectangle);
                document.addPage(page);

                try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                    contentStream.drawImage(pdImage, 0, 0, pdImage.getWidth(), pdImage.getHeight());
                }
            }

            document.save(out);
            return out;
        }
    }

    public ByteArrayOutputStream encryptPDF(MultipartFile pdfFile, String password) throws IOException {
        try (PDDocument document = PDDocument.load(pdfFile.getInputStream());
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            AccessPermission ap = new AccessPermission();
            StandardProtectionPolicy spp = new StandardProtectionPolicy(password, password, ap);
            spp.setEncryptionKeyLength(128);
            spp.setPermissions(ap);

            document.protect(spp);
            document.save(out);
            return out;
        }
    }

    public int getPageCount(MultipartFile pdfFile) throws IOException {
        try (PDDocument document = PDDocument.load(pdfFile.getInputStream())) {
            return document.getNumberOfPages();
        }
    }

    public ByteArrayOutputStream protectPDF(MultipartFile pdfFile) throws IOException {
        try (PDDocument document = PDDocument.load(pdfFile.getInputStream());
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            AccessPermission ap = new AccessPermission();
            // Set permissions
            ap.setCanPrint(true);
            ap.setCanModify(false);
            ap.setCanExtractContent(false);
            ap.setCanModifyAnnotations(false);

            // Use empty string for owner and user password = open without password
            StandardProtectionPolicy spp = new StandardProtectionPolicy("", "", ap);
            spp.setEncryptionKeyLength(128);

            document.protect(spp);
            document.save(out);
            return out;
        }
    }

    public ByteArrayOutputStream addWatermark(MultipartFile pdfFile, String watermarkText) throws IOException {
        try (PDDocument document = PDDocument.load(pdfFile.getInputStream());
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            for (PDPage page : document.getPages()) {
                try (PDPageContentStream contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
                    contentStream.beginText();
                    contentStream.setFont(PDType1Font.HELVETICA_BOLD, 40);
                    contentStream.setNonStrokingColor(300, 200, 200); // light gray
                    contentStream.setTextMatrix(Matrix.getRotateInstance(Math.toRadians(45), 150, 300));
                    contentStream.showText(watermarkText);
                    contentStream.endText();
                }
            }

            document.save(out);
            return out;
        }
    }



}
