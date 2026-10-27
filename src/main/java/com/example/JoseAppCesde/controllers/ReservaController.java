package com.example.JoseAppCesde.controllers;

import com.example.JoseAppCesde.dto.ReservaRequestDTO;
import com.example.JoseAppCesde.dto.ReservaResponseDTO;
import com.example.JoseAppCesde.services.ServiceReserva;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    @Autowired
    private ServiceReserva service;

    @GetMapping
    public List<ReservaResponseDTO> listar() {
        return service.searchReservasDB();
    }

    @GetMapping("/{id}")
    public ReservaResponseDTO obtener(@PathVariable UUID id) {
        return service.findReservaById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponseDTO crear(@Valid @RequestBody ReservaRequestDTO dto, Authentication authentication) {
        dto.setUsuarioId((UUID) authentication.getPrincipal());
        return service.saveReservaDB(dto);
    }

    @PutMapping("/{id}")
    public ReservaResponseDTO actualizar(@PathVariable UUID id, @Valid @RequestBody ReservaRequestDTO dto,
                                          Authentication authentication) {
        dto.setUsuarioId((UUID) authentication.getPrincipal());
        return service.editReservaDB(dto, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable UUID id, Authentication authentication) {
        UUID actuanteId = (UUID) authentication.getPrincipal();
        boolean esAdministrador = authentication.getAuthorities().stream()
                .anyMatch(autoridad -> autoridad.getAuthority().equals("ROLE_ADMINISTRADOR"));
        service.deleteReservaDB(id, actuanteId, esAdministrador);
    }
}
