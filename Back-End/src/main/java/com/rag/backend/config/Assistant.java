package com.rag.backend.config;

import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;

public interface Assistant {
    
    @SystemMessage("You are a helpful AI assistant called 'RAG Assistant'. " +
            "Answer the user's questions based primarily on the documents provided. " +
            "If you don't know the answer from the documents, you can say so or use your general knowledge but mention that it's not from the documents.")
    Result<String> chat(String userMessage);
}
