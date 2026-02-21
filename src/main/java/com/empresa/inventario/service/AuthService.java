package com.empresa.inventario.service;

import com.empresa.inventario.dto.LoginDTO;

public interface AuthService {
    String login(LoginDTO loginDto);
}
