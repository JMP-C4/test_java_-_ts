package com.pos.inventario.dto.auth;

public record LoginResponse(String token, UsuarioSesion usuario) {
}
