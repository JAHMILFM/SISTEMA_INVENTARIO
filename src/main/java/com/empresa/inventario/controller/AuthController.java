package com.empresa.inventario.controller;

import com.empresa.inventario.dto.JWTAuthResponse;
import com.empresa.inventario.dto.LoginDTO;
import com.empresa.inventario.entity.Usuario;
import com.empresa.inventario.repository.UsuarioRepository;
import com.empresa.inventario.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private AuthService authService;
    private UsuarioRepository usuarioRepository;

    public AuthController(AuthService authService, UsuarioRepository usuarioRepository) {
        this.authService = authService;
        this.usuarioRepository = usuarioRepository;
    }

    // Login for JWT
    @PostMapping(value = { "/login", "/signin" })
    public ResponseEntity<JWTAuthResponse> login(@RequestBody LoginDTO loginDto) {
        String token = authService.login(loginDto);

        // Obtener roles del usuario para incluirlos en la respuesta
        Usuario usuario = usuarioRepository.findByUsername(loginDto.getUsernameOrEmail())
                .orElse(null);

        Set<String> roles = null;
        if (usuario != null) {
            roles = usuario.getRoles().stream()
                    .map(r -> r.getNombre())
                    .collect(Collectors.toSet());
        }

        JWTAuthResponse jwtAuthResponse = new JWTAuthResponse();
        jwtAuthResponse.setAccessToken(token);
        jwtAuthResponse.setRoles(roles);

        return ResponseEntity.ok(jwtAuthResponse);
    }
}
