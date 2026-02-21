package com.empresa.inventario.service.impl;

import com.empresa.inventario.dto.ProductoDTO;
import com.empresa.inventario.entity.Categoria;
import com.empresa.inventario.entity.Producto;
import com.empresa.inventario.exception.ResourceNotFoundException;
import com.empresa.inventario.repository.CategoriaRepository;
import com.empresa.inventario.repository.ProductoRepository;
import com.empresa.inventario.service.ProductoService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoServiceImpl(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public ProductoDTO createProducto(ProductoDTO productoDto) {
        Producto producto = mapToEntity(productoDto);
        Producto savedProducto = productoRepository.save(producto);
        return mapToDTO(savedProducto);
    }

    @Override
    public ProductoDTO getProductoById(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));
        return mapToDTO(producto);
    }

    @Override
    public List<ProductoDTO> getAllProductos() {
        return productoRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public ProductoDTO updateProducto(Long id, ProductoDTO productoDto) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));

        producto.setNombre(productoDto.getNombre());
        producto.setSku(productoDto.getSku());
        producto.setDescripcion(productoDto.getDescripcion());
        producto.setPrecioVenta(productoDto.getPrecioVenta());
        producto.setPrecioCompra(productoDto.getPrecioCompra());
        producto.setStockActual(productoDto.getStockActual());
        producto.setStockMinimo(productoDto.getStockMinimo());

        Categoria categoria = categoriaRepository.findById(productoDto.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", productoDto.getCategoriaId()));
        producto.setCategoria(categoria);

        Producto updatedProducto = productoRepository.save(producto);
        return mapToDTO(updatedProducto);
    }

    @Override
    public void deleteProducto(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));
        productoRepository.delete(producto);
    }

    private ProductoDTO mapToDTO(Producto producto) {
        ProductoDTO dto = new ProductoDTO();
        dto.setId(producto.getId());
        dto.setSku(producto.getSku());
        dto.setNombre(producto.getNombre());
        dto.setDescripcion(producto.getDescripcion());
        dto.setPrecioVenta(producto.getPrecioVenta());
        dto.setPrecioCompra(producto.getPrecioCompra());
        dto.setStockActual(producto.getStockActual());
        dto.setStockMinimo(producto.getStockMinimo());
        dto.setCategoriaId(producto.getCategoria().getId());
        return dto;
    }

    private Producto mapToEntity(ProductoDTO dto) {
        Producto producto = new Producto();
        producto.setSku(dto.getSku());
        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecioVenta(dto.getPrecioVenta());
        producto.setPrecioCompra(dto.getPrecioCompra());
        producto.setStockActual(dto.getStockActual());
        producto.setStockMinimo(dto.getStockMinimo());

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", "id", dto.getCategoriaId()));
        producto.setCategoria(categoria);

        return producto;
    }
}
