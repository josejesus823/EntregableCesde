package com.example.JoseAppCesde.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class ReservaResponseDTO {

    private UUID id;
    private LocalDate fecha;
    private LocalTime hora;
    private EspacioResponseDTO espacio;
    private UsuarioResponseDTO usuario;

    public ReservaResponseDTO() {
    }

    public ReservaResponseDTO(UUID id, LocalDate fecha, LocalTime hora, EspacioResponseDTO espacio, UsuarioResponseDTO usuario) {
        this.id = id;
        this.fecha = fecha;
        this.hora = hora;
        this.espacio = espacio;
        this.usuario = usuario;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public EspacioResponseDTO getEspacio() {
        return espacio;
    }

    public void setEspacio(EspacioResponseDTO espacio) {
        this.espacio = espacio;
    }

    public UsuarioResponseDTO getUsuario() {
        return usuario;
    }

    public void setUsuario(UsuarioResponseDTO usuario) {
        this.usuario = usuario;
    }
}
