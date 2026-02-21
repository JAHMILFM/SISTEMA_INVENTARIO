package com.empresa.inventario.service.impl;

import com.empresa.inventario.dto.RolDTO;
import com.empresa.inventario.entity.Rol;
import com.empresa.inventario.exception.ResourceNotFoundException;
import com.empresa.inventario.repository.RolRepository;
import com.empresa.inventario.service.RolService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RolServiceImpl implements RolService {

    private final RolRepository rolRepository;

    public RolServiceImpl(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Override
    public RolDTO createRol(RolDTO rolDTO) {
        Rol rol = mapToEntity(rolDTO);
        Rol newRol = rolRepository.save(rol);
        return mapToDTO(newRol);
    }

    @Override
    public RolDTO getRolById(Long id) {
        Rol rol = rolRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Rol", "id", id));
        return mapToDTO(rol);
    }

    @Override
    public List<RolDTO> getAllRoles() {
        return rolRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public RolDTO updateRol(Long id, RolDTO rolDTO) {
        Rol rol = rolRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Rol", "id", id));
        rol.setNombre(rolDTO.getNombre());
        Rol updatedRol = rolRepository.save(rol);
        return mapToDTO(updatedRol);
    }

    @Override
    public void deleteRol(Long id) {
        Rol rol = rolRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Rol", "id", id));
        rolRepository.delete(rol);
    }

    // Convert Entity into DTO
    private RolDTO mapToDTO(Rol rol) {
        RolDTO rolDTO = new RolDTO();
        rolDTO.setId(rol.getId());
        rolDTO.setNombre(rol.getNombre());
        return rolDTO;
    }

    // Convert DTO to Entity
    private Rol mapToEntity(RolDTO rolDTO) {
        Rol rol = new Rol();
        rol.setNombre(rolDTO.getNombre());
        return rol;
    }
}
