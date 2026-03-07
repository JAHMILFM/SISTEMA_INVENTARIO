package com.empresa.inventario.repository;

import com.empresa.inventario.entity.Movimiento;
import com.empresa.inventario.entity.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    @Query("SELECT m FROM Movimiento m ORDER BY m.fechaCreacion DESC LIMIT 10")
    List<Movimiento> findTop10ByOrderByFechaCreacionDesc();

    @Query("SELECT m FROM Movimiento m WHERE m.tipo = :tipo ORDER BY m.fechaCreacion DESC LIMIT 10")
    List<Movimiento> findTop10ByTipoOrderByFechaCreacionDesc(@Param("tipo") TipoMovimiento tipo);

    @Query("SELECT m FROM Movimiento m WHERE LOWER(m.producto.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) ORDER BY m.fechaCreacion DESC LIMIT 10")
    List<Movimiento> findRecentByProductoNombre(@Param("nombre") String nombre);

    @Query("SELECT COUNT(m) FROM Movimiento m WHERE m.tipo = :tipo")
    Long countByTipo(@Param("tipo") TipoMovimiento tipo);

    @Query("SELECT SUM(m.cantidad) FROM Movimiento m WHERE m.tipo = :tipo")
    Long sumCantidadByTipo(@Param("tipo") TipoMovimiento tipo);

    @Query("SELECT m FROM Movimiento m ORDER BY m.fechaCreacion DESC LIMIT 5")
    List<Movimiento> findTop5ByOrderByFechaCreacionDesc();
}
