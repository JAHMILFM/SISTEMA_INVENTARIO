package com.empresa.inventario.controller;

import com.empresa.inventario.dto.ProductoDTO;
import com.empresa.inventario.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'OPERARIO')")
    @GetMapping
    public List<ProductoDTO> getAllProductos() {
        return productoService.getAllProductos();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'OPERARIO')")
    @GetMapping("/{id}")
    public ResponseEntity<ProductoDTO> getProductoById(@PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(productoService.getProductoById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ProductoDTO> createProducto(@Valid @RequestBody ProductoDTO productoDTO) {
        return new ResponseEntity<>(productoService.createProducto(productoDTO), HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ProductoDTO> updateProducto(@Valid @RequestBody ProductoDTO productoDTO,
            @PathVariable(name = "id") Long id) {
        ProductoDTO productoResponse = productoService.updateProducto(id, productoDTO);
        return new ResponseEntity<>(productoResponse, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProducto(@PathVariable(name = "id") Long id) {
        productoService.deleteProducto(id);
        return new ResponseEntity<>("Producto eliminado exitosamente.", HttpStatus.OK);
    }
}
