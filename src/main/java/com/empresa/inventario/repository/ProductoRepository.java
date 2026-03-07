package com.empresa.inventario.repository;

import com.empresa.inventario.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Query("SELECT p FROM Producto p WHERE p.stockActual < p.stockMinimo")
    List<Producto> findProductosBajoStock();

    @Query("SELECT p FROM Producto p WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    List<Producto> findByNombreContainingIgnoreCase(@Param("nombre") String nombre);

    @Query("SELECT p FROM Producto p WHERE LOWER(p.sku) = LOWER(:sku)")
    Optional<Producto> findBySkuIgnoreCase(@Param("sku") String sku);

    @Query("SELECT p FROM Producto p JOIN p.categoria c WHERE LOWER(c.nombre) LIKE LOWER(CONCAT('%', :categoria, '%'))")
    List<Producto> findByCategoriaContainingIgnoreCase(@Param("categoria") String categoria);

    @Query("SELECT SUM(p.stockActual * p.precioVenta) FROM Producto p")
    java.math.BigDecimal sumValorInventario();

    @Query("SELECT p FROM Producto p ORDER BY p.stockActual ASC")
    List<Producto> findAllOrderByStockAsc();

    @Query("SELECT p FROM Producto p ORDER BY p.stockActual DESC LIMIT 5")
    List<Producto> findTop5ByOrderByStockDesc();
}
