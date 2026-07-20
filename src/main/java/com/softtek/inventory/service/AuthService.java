package com.softtek.inventory.service;

import com.softtek.inventory.dto.request.LoginRequest;
import com.softtek.inventory.dto.response.AuthResponse;
import com.softtek.inventory.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/**
 * Servicio de autenticación que valida credenciales y genera tokens JWT.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /**
     * Autentica un usuario y genera un token JWT.
     *
     * @param request los datos de login
     * @return respuesta de autenticación con token
     */
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        String role = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.replace("ROLE_", ""))
                .findFirst()
                .orElse("USER");

        String token = jwtService.generateToken(userDetails, role);

        return AuthResponse.bearer(token, userDetails.getUsername(), role, jwtService.getExpirationMs());
    }
}
