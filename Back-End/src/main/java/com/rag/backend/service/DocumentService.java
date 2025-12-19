package com.rag.backend.service;

import com.rag.backend.dto.Dtos;
import dev.langchain4j.data.document.Document;
// import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
// import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
// import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class DocumentService {

    private final Path uploadDir;
    private final EmbeddingStoreIngestor ingestor;

    public DocumentService(EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel) {
        this.uploadDir = Paths.get("d:\\RAG-JAVA\\Back-End\\uploads"); // Absolute path as per plan
        
        // Ensure upload directory exists
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage", e);
        }

        // Configure ingestor
        this.ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(DocumentSplitters.recursive(1000, 200))
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();
    }

    public Dtos.DocumentListResponse listDocuments() {
        try (Stream<Path> paths = Files.list(this.uploadDir)) {
            List<Dtos.DocumentDto> docs = paths
                    .filter(Files::isRegularFile)
                    .map(path -> {
                        File file = path.toFile();
                        String type = getExtension(file.getName());
                        String size = String.format("%.2f", (double) file.length() / (1024 * 1024));
                        return new Dtos.DocumentDto(file.getName(), type, size);
                    })
                    .collect(Collectors.toList());
            return new Dtos.DocumentListResponse(docs);
        } catch (IOException e) {
            throw new RuntimeException("Failed to list files", e);
        }
    }

    public void uploadDocument(MultipartFile file) throws IOException {
        // Save file
        String filename = file.getOriginalFilename();
        Path targetPath = this.uploadDir.resolve(filename);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        // Extract text based on extension
        String text = extractText(targetPath);

        // Create LangChain4j Document
        Document document = Document.from(text, dev.langchain4j.data.document.Metadata.from("filename", filename));

        // Ingest
        ingestor.ingest(document);
        System.out.println("Ingested document: " + filename);
    }

    private String extractText(Path path) throws IOException {
        String filename = path.getFileName().toString().toLowerCase();
        if (filename.endsWith(".pdf")) {
            try (PDDocument document = PDDocument.load(path.toFile())) {
                PDFTextStripper stripper = new PDFTextStripper();
                return stripper.getText(document);
            }
        } else if (filename.endsWith(".txt")) {
            return Files.readString(path);
        } else {
            // Fallback or error
            // For now, if we can't read it, we return empty or throw. 
            // The frontend filters types, but let's assume text based for others
             return Files.readString(path);
        }
    }

    private String getExtension(String filename) {
        int lastIndexOf = filename.lastIndexOf(".");
        if (lastIndexOf == -1) {
            return ""; // empty extension
        }
        return filename.substring(lastIndexOf + 1).toLowerCase();
    }
}
