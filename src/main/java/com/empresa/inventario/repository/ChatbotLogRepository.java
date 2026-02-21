package com.empresa.inventario.repository;

import com.empresa.inventario.entity.ChatbotLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatbotLogRepository extends JpaRepository<ChatbotLog, Long> {
    List<ChatbotLog> findByUsuarioOrderByFechaDesc(String usuario);
}
