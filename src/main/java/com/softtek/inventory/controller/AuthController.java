package com.softtek.inventory.controller;

import com.softtek.inventory.dto.request.LoginRequest;
import com.softtek.inventory.dto.response.ApiResponse;
import com.softtek.inventory.dto.response.AuthResponse;
import com.softtek.inventory.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador de autenticacion que expone el endpoint de login para obtener
 * tokens JWT.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacion", description = "Emision de tokens JWT")
public class AuthController {

    private final AuthService authService;

    /**
     * Endpoint de login que autentica al usuario y devuelve un token JWT.
     *
     * @param request credenciales de usuario (username y password)
     * @return token JWT en `AuthResponse` si la autenticacion es exitosa
     */
    @Operation(summary = "Autenticar usuario y obtener token JWT")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse data = authService.login(request);
        return ResponseEntity.ok(new ApiResponse<>(200, "Autenticación exitosa", data));
    }
}
