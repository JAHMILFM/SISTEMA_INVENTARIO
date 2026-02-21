package com.empresa.inventario.controller;

import com.empresa.inventario.dto.CrearUsuarioDTO;
import com.empresa.inventario.dto.UsuarioDTO;
import com.empresa.inventario.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> getAllUsuarios() {
        return ResponseEntity.ok(usuarioService.getAllUsuarios());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> createUsuario(@RequestBody CrearUsuarioDTO dto) {
        try {
            UsuarioDTO created = usuarioService.createUsuario(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/roles")
    public ResponseEntity<UsuarioDTO> updateRoles(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        List<Long> rolIdsList = body.get("rolIds");
        Set<Long> rolIds = rolIdsList.stream().collect(Collectors.toSet());
        return ResponseEntity.ok(usuarioService.updateUsuarioRoles(id, rolIds));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUsuario(@PathVariable Long id) {
        usuarioService.deleteUsuario(id);
        return ResponseEntity.noContent().build();
    }
}
