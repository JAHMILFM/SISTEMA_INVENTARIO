package com.empresa.inventario.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.Set;

@Getter
@Setter
public class UsuarioDTO {
    private Long id;
    private String username;
    private String email;
    private String nombre;
    private Set<String> roles;
}
