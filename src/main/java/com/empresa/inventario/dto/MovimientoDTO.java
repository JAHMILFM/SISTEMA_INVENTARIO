package com.empresa.inventario.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class MovimientoDTO {
    private Long id;
    private Long productoId; // Open for input
    private Long almacenId; // Open for input
    private String productoNombre;
    private String almacenNombre;
    private String tipo;
    private Integer cantidad;
    private String observacion;
    private LocalDateTime fecha;
    private String usuario;
}
