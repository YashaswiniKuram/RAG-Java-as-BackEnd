package com.rag.backend.controller;

import com.rag.backend.dto.Dtos;
import com.rag.backend.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @GetMapping("/documents")
    public Dtos.DocumentListResponse listDocuments() {
        return documentService.listDocuments();
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(new Dtos.ErrorResponse("File is empty"));
        }

        try {
            documentService.uploadDocument(file);
            return ResponseEntity.ok(Collections.singletonMap("status", "uploaded"));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(new Dtos.ErrorResponse("Upload failed: " + e.getMessage()));
        }
    }
}
