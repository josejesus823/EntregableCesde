package com.example.JoseAppCesde.services;

import com.example.JoseAppCesde.models.Usuario;
import com.example.JoseAppCesde.repository.IRepositoryUsuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ServiceUsuario {
    @Autowired
    private IRepositoryUsuario repository;

    public boolean saveUserDB(Usuario dataUser){
        //Validar que datos me envia y si estos cumplen las reglas del negocio
        //Guardar los datos en BD con ayuda del repositorio
        return false;
    }
    public boolean editUserDB(Usuario dataUser, UUID id){
        //Validar que datos me envia y si estos cumplen las reglas del negocio
        //Modificar los datos en BD con ayuda del repositorio
        return false;
    }
    public boolean deleteUserDB(UUID id){
        //Buscar y validar si el ID que me envian existe
        //Elimino el registro en DB
        return false;
    }
    public boolean searchUsersDB(){
        //**** Dependiendo del parametro de busqueda debo implementar validaciones ****
        //Devuelvo los usuarios o usuario que encuentre en la base en DB
        return false;
    }
}
