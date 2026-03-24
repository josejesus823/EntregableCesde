package com.example.JoseAppCesde.services;

import com.example.JoseAppCesde.models.Espacio;
import com.example.JoseAppCesde.models.Reserva;
import com.example.JoseAppCesde.repository.IRepositoryEspacio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ServiceEspacio {

    @Autowired
    private IRepositoryEspacio repository;

    public boolean saveEspacioDB(Espacio dataEspacio){
        return false;
    }

    public boolean editEspacioDB(Reserva dataEspacio, UUID id){
        return false;
    }

    public boolean deleteEspacioDB(UUID id){
        return false;
    }

    public boolean searchEspaciosDB(){
        return false;
    }
}
