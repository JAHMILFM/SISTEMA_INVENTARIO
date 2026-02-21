package com.empresa.inventario.service;

import com.empresa.inventario.dto.CrearUsuarioDTO;
import com.empresa.inventario.dto.UsuarioDTO;
import java.util.List;

public interface UsuarioService {
    List<UsuarioDTO> getAllUsuarios();

    UsuarioDTO createUsuario(CrearUsuarioDTO dto);

    UsuarioDTO updateUsuarioRoles(Long id, java.util.Set<Long> rolIds);

    void deleteUsuario(Long id);
}
