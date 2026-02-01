package com.ai.backend.service;

import com.ai.backend.entity.Document;
import com.ai.backend.repository.DocumentRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentService {

    private final DocumentRepository repository;

    public DocumentService(DocumentRepository repository) {
        this.repository = repository;
    }

    public Document savePdf(MultipartFile file) throws Exception {

        // Load PDF
        PDDocument pdf = PDDocument.load(file.getInputStream());

        // Extract text
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(pdf);

        pdf.close();

        // Save to DB
        Document doc = new Document();
        doc.setFileName(file.getOriginalFilename());
        doc.setExtractedText(text);
        doc.setFileType("PDF");

        return repository.save(doc);
    }
    public Document saveDocument(String fileName, String text, String type) {

    Document doc = new Document();
    doc.setFileName(fileName);
    doc.setExtractedText(text);
    doc.setFileType(type);

    return repository.save(doc);
}
public Document getDocumentById(Long id) {
    return repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Document not found"));
}

}
