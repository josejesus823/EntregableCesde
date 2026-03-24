package com.example.JoseAppCesde.repository;

import com.example.JoseAppCesde.models.Espacio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.rmi.server.UID;
import java.util.UUID;

@Repository
public interface IRepositoryEspacio extends JpaRepository<Espacio, UUID> {
}
