package com.empresa.inventario.service;

import com.empresa.inventario.dto.ChatbotRequestDTO;
import com.empresa.inventario.dto.ChatbotResponseDTO;

public interface ChatbotService {
    ChatbotResponseDTO procesarPregunta(ChatbotRequestDTO request, String username);
}
