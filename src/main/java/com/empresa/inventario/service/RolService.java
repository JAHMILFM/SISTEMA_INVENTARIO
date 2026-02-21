package com.empresa.inventario.service;

import com.empresa.inventario.dto.RolDTO;
import java.util.List;

public interface RolService {
    RolDTO createRol(RolDTO rolDTO);

    RolDTO getRolById(Long id);

    List<RolDTO> getAllRoles();

    RolDTO updateRol(Long id, RolDTO rolDTO);

    void deleteRol(Long id);
}
