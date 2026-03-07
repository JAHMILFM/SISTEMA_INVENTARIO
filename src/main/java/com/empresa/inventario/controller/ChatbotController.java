package com.empresa.inventario.controller;

import com.empresa.inventario.dto.ChatbotRequestDTO;
import com.empresa.inventario.dto.ChatbotResponseDTO;
import com.empresa.inventario.entity.ChatbotLog;
import com.empresa.inventario.repository.ChatbotLogRepository;
import com.empresa.inventario.service.ChatbotService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    private final ChatbotService chatbotService;
    private final ChatbotLogRepository chatbotLogRepository;

    public ChatbotController(ChatbotService chatbotService, ChatbotLogRepository chatbotLogRepository) {
        this.chatbotService = chatbotService;
        this.chatbotLogRepository = chatbotLogRepository;
    }

    @PostMapping("/preguntar")
    public ResponseEntity<ChatbotResponseDTO> preguntar(@RequestBody ChatbotRequestDTO request,
            Authentication authentication) {
        return ResponseEntity.ok(chatbotService.procesarPregunta(request, authentication.getName()));
    }

    @GetMapping("/historial")
    public ResponseEntity<List<ChatbotLog>> historial(Authentication authentication) {
        List<ChatbotLog> logs = chatbotLogRepository.findByUsuarioOrderByFechaDesc(authentication.getName());
        return ResponseEntity.ok(logs);
    }
}
