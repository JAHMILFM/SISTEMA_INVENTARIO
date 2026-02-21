package com.empresa.inventario.service;

import com.empresa.inventario.dto.MovimientoDTO;
import java.util.List;

public interface MovimientoService {
    List<MovimientoDTO> getAllMovimientos();

    MovimientoDTO createMovimiento(MovimientoDTO movimientoDTO);
}
