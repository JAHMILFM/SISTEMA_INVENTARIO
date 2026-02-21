package com.empresa.inventario.repository;

import com.empresa.inventario.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    @Query("SELECT m FROM Movimiento m ORDER BY m.fechaCreacion DESC LIMIT 10")
    List<Movimiento> findTop10ByOrderByFechaCreacionDesc();
}
