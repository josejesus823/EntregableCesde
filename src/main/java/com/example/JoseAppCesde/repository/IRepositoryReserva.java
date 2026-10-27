package com.example.JoseAppCesde.repository;

import com.example.JoseAppCesde.models.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface IRepositoryReserva extends JpaRepository<Reserva, UUID> {
    List<Reserva> findByEspacioIdAndFecha(UUID espacioId, LocalDate fecha);

    List<Reserva> findByUsuarioId(UUID usuarioId);
}
