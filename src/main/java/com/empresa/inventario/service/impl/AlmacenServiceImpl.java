package com.empresa.inventario.service.impl;

import com.empresa.inventario.dto.AlmacenDTO;
import com.empresa.inventario.entity.Almacen;
import com.empresa.inventario.repository.AlmacenRepository;
import com.empresa.inventario.service.AlmacenService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlmacenServiceImpl implements AlmacenService {

    private final AlmacenRepository almacenRepository;

    public AlmacenServiceImpl(AlmacenRepository almacenRepository) {
        this.almacenRepository = almacenRepository;
    }

    @Override
    public List<AlmacenDTO> getAllAlmacenes() {
        return almacenRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private AlmacenDTO mapToDTO(Almacen a) {
        AlmacenDTO dto = new AlmacenDTO();
        dto.setId(a.getId());
        dto.setNombre(a.getNombre());
        dto.setUbicacion(a.getUbicacion());
        return dto;
    }
}
