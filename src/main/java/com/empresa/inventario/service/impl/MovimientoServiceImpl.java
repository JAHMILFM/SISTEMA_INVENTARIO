package com.empresa.inventario.service.impl;

import com.empresa.inventario.dto.MovimientoDTO;
import com.empresa.inventario.entity.Almacen;
import com.empresa.inventario.entity.Movimiento;
import com.empresa.inventario.entity.Producto;
import com.empresa.inventario.entity.TipoMovimiento;
import com.empresa.inventario.exception.ResourceNotFoundException;
import com.empresa.inventario.repository.AlmacenRepository;
import com.empresa.inventario.repository.MovimientoRepository;
import com.empresa.inventario.repository.ProductoRepository;
import com.empresa.inventario.service.MovimientoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovimientoServiceImpl implements MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final ProductoRepository productoRepository;
    private final AlmacenRepository almacenRepository;

    public MovimientoServiceImpl(MovimientoRepository movimientoRepository,
            ProductoRepository productoRepository,
            AlmacenRepository almacenRepository) {
        this.movimientoRepository = movimientoRepository;
        this.productoRepository = productoRepository;
        this.almacenRepository = almacenRepository;
    }

    @Override
    public List<MovimientoDTO> getAllMovimientos() {
        return movimientoRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MovimientoDTO createMovimiento(MovimientoDTO movimientoDTO) {
        Producto producto = productoRepository.findById(movimientoDTO.getProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", movimientoDTO.getProductoId()));

        Almacen almacen = almacenRepository.findById(movimientoDTO.getAlmacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacen", "id", movimientoDTO.getAlmacenId()));

        TipoMovimiento tipo = TipoMovimiento.valueOf(movimientoDTO.getTipo().toUpperCase());

        // Update Stock
        if (tipo == TipoMovimiento.SALIDA) {
            if (producto.getStockActual() < movimientoDTO.getCantidad()) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para realizar la salida. Stock actual: " + producto.getStockActual());
            }
            producto.setStockActual(producto.getStockActual() - movimientoDTO.getCantidad());
        } else if (tipo == TipoMovimiento.ENTRADA) {
            producto.setStockActual(producto.getStockActual() + movimientoDTO.getCantidad());
        } else if (tipo == TipoMovimiento.AJUSTE) {
            // Logic for adjustment could vary, assumed setting or delta.
            // For simplicity, let's assume 'AJUSTE' adds/subtracts like others or resets?
            // Usually Ajuste might be + or -. Here we treat as generic or just update stock
            // directly?
            // Let's treat AJUSTE as setting the stock or just adding/removing based on
            // sign?
            // For safety in this demo, treat AJUSTE same as ENTRADA/SALIDA logic?
            // User likely selects TYPE. Let's assume AJUSTE acts like ENTRADA for now
            // unless specified negative.
            // Better behavior: AJUSTE updates stock to the specific value? No, usually
            // movement is a delta.
            // Let's block AJUSTE for now or treat as ENTRADA.
            producto.setStockActual(producto.getStockActual() + movimientoDTO.getCantidad());
        }
        productoRepository.save(producto);

        Movimiento movimiento = new Movimiento();
        movimiento.setProducto(producto);
        movimiento.setAlmacen(almacen);
        movimiento.setTipo(tipo);
        movimiento.setCantidad(movimientoDTO.getCantidad());
        movimiento.setObservacion(movimientoDTO.getObservacion());

        Movimiento savedMovimiento = movimientoRepository.save(movimiento);
        return mapToDTO(savedMovimiento);
    }

    private MovimientoDTO mapToDTO(Movimiento m) {
        MovimientoDTO dto = new MovimientoDTO();
        dto.setId(m.getId());
        dto.setProductoId(m.getProducto().getId());
        dto.setAlmacenId(m.getAlmacen().getId());
        dto.setProductoNombre(m.getProducto() != null ? m.getProducto().getNombre() : "Unknown");
        dto.setAlmacenNombre(m.getAlmacen() != null ? m.getAlmacen().getNombre() : "Unknown");
        dto.setTipo(m.getTipo().name());
        dto.setCantidad(m.getCantidad());
        dto.setObservacion(m.getObservacion());
        dto.setFecha(m.getFechaCreacion());
        dto.setUsuario(m.getCreadoPor());
        return dto;
    }
}
