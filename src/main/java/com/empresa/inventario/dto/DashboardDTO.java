package com.empresa.inventario.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class DashboardDTO {
    private long totalProductos;
    private long totalStock; // Sum of all stock
    private long productosBajoStock;
    private List<MovimientoResumenDTO> movimientosRecientes;

    @Getter
    @Setter
    public static class MovimientoResumenDTO {
        private String producto;
        private String tipo;
        private Integer cantidad;
        private String fecha;
        private String usuario;
    }
}
