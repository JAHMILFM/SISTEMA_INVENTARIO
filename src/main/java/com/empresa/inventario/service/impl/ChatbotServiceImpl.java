package com.empresa.inventario.service.impl;

import com.empresa.inventario.dto.ChatbotRequestDTO;
import com.empresa.inventario.dto.ChatbotResponseDTO;
import com.empresa.inventario.entity.ChatbotLog;
import com.empresa.inventario.repository.ChatbotLogRepository;
import com.empresa.inventario.service.ChatbotService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ChatbotServiceImpl implements ChatbotService {

    private final ChatbotLogRepository chatbotLogRepository;

    public ChatbotServiceImpl(ChatbotLogRepository chatbotLogRepository) {
        this.chatbotLogRepository = chatbotLogRepository;
    }

    @Override
    public ChatbotResponseDTO procesarPregunta(ChatbotRequestDTO request, String username) {

        // Aquí iría la integración con OpenAI o servicio externo en el futuro
        String respuestaMock = "Esta es una respuesta automática del sistema. El módulo de IA se integrará pronto.";

        // Guardar log
        ChatbotLog log = new ChatbotLog();
        log.setPregunta(request.getPregunta());
        log.setRespuesta(respuestaMock);
        log.setUsuario(username);
        log.setFecha(LocalDateTime.now());

        chatbotLogRepository.save(log);

        return new ChatbotResponseDTO(respuestaMock);
    }
}
