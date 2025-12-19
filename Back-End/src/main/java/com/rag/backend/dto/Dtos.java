package com.rag.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class Dtos {

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HealthResponse {
        private String status;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DocumentDto {
        private String filename;
        private String type;
        private String size_mb;
    }
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DocumentListResponse {
        private List<DocumentDto> documents;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AskRequest {
        private String question;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AskResponse {
        private String answer;
        private List<String> sources;
    }
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ErrorResponse {
        private String error;
    }
}
