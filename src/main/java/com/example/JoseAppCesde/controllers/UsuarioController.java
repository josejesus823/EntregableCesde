package com.example.JoseAppCesde.controllers;

import com.example.JoseAppCesde.dto.RespuestaLoginDTO;
import com.example.JoseAppCesde.dto.UsuarioRequestDTO;
import com.example.JoseAppCesde.dto.UsuarioResponseDTO;
import com.example.JoseAppCesde.security.JwtService;
import com.example.JoseAppCesde.services.ServiceUsuario;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private ServiceUsuario service;

    @Autowired
    private JwtService jwtService;

    @GetMapping
    public List<UsuarioResponseDTO> listar() {
        return service.searchUsersDB();
    }

    @GetMapping("/{id}")
    public UsuarioResponseDTO obtener(@PathVariable UUID id) {
        return service.findUserById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaLoginDTO crear(@Valid @RequestBody UsuarioRequestDTO dto) {
        UsuarioResponseDTO usuario = service.saveUserDB(dto);
        String token = jwtService.generarToken(usuario.getId(), usuario.getRol());
        return new RespuestaLoginDTO(token, usuario);
    }

    @PutMapping("/{id}")
    public UsuarioResponseDTO actualizar(@PathVariable UUID id, @Valid @RequestBody UsuarioRequestDTO dto) {
        return service.editUserDB(dto, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminar(@PathVariable UUID id) {
        service.deleteUserDB(id);
    }
}
