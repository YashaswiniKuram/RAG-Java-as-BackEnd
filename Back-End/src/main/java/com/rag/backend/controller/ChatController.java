package com.rag.backend.controller;

import com.rag.backend.config.Assistant;
import com.rag.backend.dto.Dtos;
import dev.langchain4j.service.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ChatController {

    private final Assistant assistant;

    @PostMapping("/ask")
    public Dtos.AskResponse ask(@RequestBody Dtos.AskRequest request) {
        Result<String> result = assistant.chat(request.getQuestion());
        
        List<String> sources = result.sources() == null ? List.of() : result.sources().stream()
                .map(Object::toString) // Metadata access is not directly available on Content in this version
                .distinct()
                .collect(Collectors.toList());

        return new Dtos.AskResponse(result.content(), sources);
    }
}
