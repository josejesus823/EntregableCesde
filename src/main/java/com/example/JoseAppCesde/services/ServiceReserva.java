package com.example.JoseAppCesde.services;

import com.example.JoseAppCesde.models.Reserva;
import com.example.JoseAppCesde.repository.IRepositoryReserva;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ServiceReserva {
    @Autowired
    private IRepositoryReserva repository;

    public boolean saveReservaDB(Reserva dataReserva){
        return false;
    }

    public boolean editReservaDB(Reserva dataReserva, UUID id){
        return false;
    }

    public boolean deleteReservaDB(UUID id){
        return false;
    }

    public boolean searchReservasDB(){
        return false;
    }
}
