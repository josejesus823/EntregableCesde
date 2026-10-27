package com.example.JoseAppCesde.controllers;

import com.example.JoseAppCesde.dto.LoginRequestDTO;
import com.example.JoseAppCesde.dto.RespuestaLoginDTO;
import com.example.JoseAppCesde.dto.UsuarioResponseDTO;
import com.example.JoseAppCesde.security.JwtService;
import com.example.JoseAppCesde.services.ServiceUsuario;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private ServiceUsuario service;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/login")
    public RespuestaLoginDTO login(@Valid @RequestBody LoginRequestDTO dto) {
        UsuarioResponseDTO usuario = service.login(dto);
        String token = jwtService.generarToken(usuario.getId(), usuario.getRol());
        return new RespuestaLoginDTO(token, usuario);
    }
}
