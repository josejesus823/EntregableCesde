package com.example.JoseAppCesde.controllers;

import com.example.JoseAppCesde.dto.EspacioRequestDTO;
import com.example.JoseAppCesde.dto.EspacioResponseDTO;
import com.example.JoseAppCesde.services.ServiceEspacio;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/espacios")
public class EspacioController {

    @Autowired
    private ServiceEspacio service;

    @GetMapping
    public List<EspacioResponseDTO> listar() {
        return service.searchEspaciosDB();
    }

    @GetMapping("/{id}")
    public EspacioResponseDTO obtener(@PathVariable UUID id) {
        return service.findEspacioById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EspacioResponseDTO crear(@Valid @RequestBody EspacioRequestDTO dto) {
        return service.saveEspacioDB(dto);
    }

    @PutMapping("/{id}")
    public EspacioResponseDTO actualizar(@PathVariable UUID id, @Valid @RequestBody EspacioRequestDTO dto) {
        return service.editEspacioDB(dto, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable UUID id) {
        service.deleteEspacioDB(id);
    }
}
