package com.example.JoseAppCesde.repository;

import com.example.JoseAppCesde.models.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IRepositoryReserva extends JpaRepository<Reserva, UUID> {
}
