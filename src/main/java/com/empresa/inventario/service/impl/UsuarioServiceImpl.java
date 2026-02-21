package com.empresa.inventario.service.impl;

import com.empresa.inventario.dto.CrearUsuarioDTO;
import com.empresa.inventario.dto.UsuarioDTO;
import com.empresa.inventario.entity.Rol;
import com.empresa.inventario.entity.Usuario;
import com.empresa.inventario.exception.ResourceNotFoundException;
import com.empresa.inventario.repository.RolRepository;
import com.empresa.inventario.repository.UsuarioRepository;
import com.empresa.inventario.service.UsuarioService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<UsuarioDTO> getAllUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public UsuarioDTO createUsuario(CrearUsuarioDTO dto) {
        if (usuarioRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("El username '" + dto.getUsername() + "' ya está en uso.");
        }
        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("El email '" + dto.getEmail() + "' ya está registrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(dto.getUsername());
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        usuario.setEmail(dto.getEmail());
        usuario.setNombre(dto.getNombre());

        Set<Rol> roles = new HashSet<>();
        if (dto.getRolIds() != null && !dto.getRolIds().isEmpty()) {
            for (Long rolId : dto.getRolIds()) {
                Rol rol = rolRepository.findById(rolId)
                        .orElseThrow(() -> new ResourceNotFoundException("Rol", "id", rolId));
                roles.add(rol);
            }
        }
        usuario.setRoles(roles);

        Usuario saved = usuarioRepository.save(usuario);
        return mapToDTO(saved);
    }

    @Override
    public UsuarioDTO updateUsuarioRoles(Long id, Set<Long> rolIds) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        Set<Rol> roles = new HashSet<>();
        for (Long rolId : rolIds) {
            Rol rol = rolRepository.findById(rolId)
                    .orElseThrow(() -> new ResourceNotFoundException("Rol", "id", rolId));
            roles.add(rol);
        }
        usuario.setRoles(roles);

        Usuario saved = usuarioRepository.save(usuario);
        return mapToDTO(saved);
    }

    @Override
    public void deleteUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
        usuarioRepository.delete(usuario);
    }

    private UsuarioDTO mapToDTO(Usuario u) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(u.getId());
        dto.setUsername(u.getUsername());
        dto.setEmail(u.getEmail());
        dto.setNombre(u.getNombre());
        dto.setRoles(u.getRoles().stream()
                .map(r -> r.getNombre())
                .collect(Collectors.toSet()));
        return dto;
    }
}
