package com.empresa.inventario.service.impl;

import com.empresa.inventario.dto.DashboardDTO;
import com.empresa.inventario.entity.Movimiento;
import com.empresa.inventario.entity.Producto;
import com.empresa.inventario.repository.MovimientoRepository;
import com.empresa.inventario.repository.ProductoRepository;
import com.empresa.inventario.service.DashboardService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final ProductoRepository productoRepository;
    private final MovimientoRepository movimientoRepository;

    public DashboardServiceImpl(ProductoRepository productoRepository, MovimientoRepository movimientoRepository) {
        this.productoRepository = productoRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Override
    public DashboardDTO getDashboardData() {
        DashboardDTO dto = new DashboardDTO();
        List<Producto> productos = productoRepository.findAll();

        dto.setTotalProductos(productos.size());
        dto.setTotalStock(productos.stream().mapToLong(Producto::getStockActual).sum());
        dto.setProductosBajoStock(productos.stream().filter(p -> p.getStockActual() < p.getStockMinimo()).count());

        List<Movimiento> recientes = movimientoRepository.findTop10ByOrderByFechaCreacionDesc();

        dto.setMovimientosRecientes(recientes.stream().map(m -> {
            DashboardDTO.MovimientoResumenDTO mo = new DashboardDTO.MovimientoResumenDTO();
            mo.setProducto(m.getProducto().getNombre());
            mo.setTipo(m.getTipo().toString());
            mo.setCantidad(m.getCantidad());
            mo.setFecha(m.getFechaCreacion().toString());
            mo.setUsuario(m.getCreadoPor());
            return mo;
        }).collect(Collectors.toList()));

        return dto;
    }
}
