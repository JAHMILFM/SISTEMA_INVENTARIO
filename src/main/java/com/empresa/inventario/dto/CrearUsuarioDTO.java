package com.empresa.inventario.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.Set;

@Getter
@Setter
public class CrearUsuarioDTO {
    private String username;
    private String password;
    private String email;
    private String nombre;
    private Set<Long> rolIds;
}
