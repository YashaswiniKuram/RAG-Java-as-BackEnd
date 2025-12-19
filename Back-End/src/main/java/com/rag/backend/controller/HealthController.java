package com.rag.backend.controller;

import com.rag.backend.dto.Dtos;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Dtos.HealthResponse health() {
        return new Dtos.HealthResponse("ok");
    }
}
