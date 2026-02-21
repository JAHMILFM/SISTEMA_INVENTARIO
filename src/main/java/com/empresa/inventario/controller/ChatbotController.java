package com.empresa.inventario.controller;

import com.empresa.inventario.dto.ChatbotRequestDTO;
import com.empresa.inventario.dto.ChatbotResponseDTO;
import com.empresa.inventario.service.ChatbotService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    private final ChatbotService chatbotService;

    public ChatbotController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping("/preguntar")
    public ResponseEntity<ChatbotResponseDTO> preguntar(@RequestBody ChatbotRequestDTO request,
            Authentication authentication) {
        return ResponseEntity.ok(chatbotService.procesarPregunta(request, authentication.getName()));
    }
}
