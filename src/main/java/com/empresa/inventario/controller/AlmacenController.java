package com.empresa.inventario.controller;

import com.empresa.inventario.dto.AlmacenDTO;
import com.empresa.inventario.service.AlmacenService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/almacenes")
public class AlmacenController {

    private final AlmacenService almacenService;

    public AlmacenController(AlmacenService almacenService) {
        this.almacenService = almacenService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'OPERARIO')")
    @GetMapping
    public ResponseEntity<List<AlmacenDTO>> getAllAlmacenes() {
        return ResponseEntity.ok(almacenService.getAllAlmacenes());
    }
}
