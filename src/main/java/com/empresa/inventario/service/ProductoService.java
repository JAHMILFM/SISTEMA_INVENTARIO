package com.empresa.inventario.service;

import com.empresa.inventario.dto.ProductoDTO;
import java.util.List;

public interface ProductoService {
    ProductoDTO createProducto(ProductoDTO productoDto);

    ProductoDTO getProductoById(Long id);

    List<ProductoDTO> getAllProductos();

    ProductoDTO updateProducto(Long id, ProductoDTO productoDto);

    void deleteProducto(Long id);
}
