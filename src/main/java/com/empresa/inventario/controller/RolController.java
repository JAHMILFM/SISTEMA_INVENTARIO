package com.empresa.inventario.controller;

import com.empresa.inventario.dto.RolDTO;
import com.empresa.inventario.service.RolService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RolController {

    private final RolService rolService;

    public RolController(RolService rolService) {
        this.rolService = rolService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<RolDTO> createRol(@RequestBody RolDTO rolDTO) {
        return new ResponseEntity<>(rolService.createRol(rolDTO), HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<RolDTO> getAllRoles() {
        return rolService.getAllRoles();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<RolDTO> getRolById(@PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(rolService.getRolById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<RolDTO> updateRol(@RequestBody RolDTO rolDTO, @PathVariable(name = "id") Long id) {
        RolDTO rolResponse = rolService.updateRol(id, rolDTO);
        return new ResponseEntity<>(rolResponse, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRol(@PathVariable(name = "id") Long id) {
        rolService.deleteRol(id);
        return new ResponseEntity<>("Rol eliminado exitosamente", HttpStatus.OK);
    }
}
