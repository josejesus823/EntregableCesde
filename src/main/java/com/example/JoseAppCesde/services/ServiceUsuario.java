package com.example.JoseAppCesde.services;

import com.example.JoseAppCesde.dto.LoginRequestDTO;
import com.example.JoseAppCesde.dto.UsuarioRequestDTO;
import com.example.JoseAppCesde.dto.UsuarioResponseDTO;
import com.example.JoseAppCesde.exception.BusinessException;
import com.example.JoseAppCesde.exception.ResourceNotFoundException;
import com.example.JoseAppCesde.models.Usuario;
import com.example.JoseAppCesde.repository.IRepositoryUsuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ServiceUsuario {

    @Autowired
    private IRepositoryUsuario repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<UsuarioResponseDTO> searchUsersDB() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public UsuarioResponseDTO findUserById(UUID id) {
        Usuario usuario = buscarOLanzar(id);
        return toResponse(usuario);
    }

    @Transactional
    public UsuarioResponseDTO saveUserDB(UsuarioRequestDTO dataUser) {
        if (repository.existsByEmail(dataUser.getCorreo())) {
            throw new BusinessException("El correo ya esta registrado");
        }
        Usuario usuario = new Usuario();
        usuario.setName(dataUser.getNombre());
        usuario.setEmail(dataUser.getCorreo());
        usuario.setPassword(passwordEncoder.encode(dataUser.getContrasena()));
        usuario.setRole(dataUser.getRol());
        return toResponse(repository.save(usuario));
    }

    @Transactional
    public UsuarioResponseDTO editUserDB(UsuarioRequestDTO dataUser, UUID id) {
        Usuario usuario = buscarOLanzar(id);
        if (!usuario.getEmail().equalsIgnoreCase(dataUser.getCorreo()) && repository.existsByEmail(dataUser.getCorreo())) {
            throw new BusinessException("El correo ya esta registrado");
        }
        usuario.setName(dataUser.getNombre());
        usuario.setEmail(dataUser.getCorreo());
        usuario.setRole(dataUser.getRol());
        if (dataUser.getContrasena() != null && !dataUser.getContrasena().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(dataUser.getContrasena()));
        }
        return toResponse(repository.save(usuario));
    }

    @Transactional
    public void deleteUserDB(UUID id) {
        buscarOLanzar(id);
        repository.deleteById(id);
    }

    public UsuarioResponseDTO login(LoginRequestDTO credenciales) {
        Usuario usuario = repository.findByEmail(credenciales.getCorreo())
                .orElseThrow(() -> new BusinessException("Credenciales invalidas"));
        if (!passwordEncoder.matches(credenciales.getContrasena(), usuario.getPassword())) {
            throw new BusinessException("Credenciales invalidas");
        }
        return toResponse(usuario);
    }

    private Usuario buscarOLanzar(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    private UsuarioResponseDTO toResponse(Usuario usuario) {
        return new UsuarioResponseDTO(usuario.getId(), usuario.getName(), usuario.getEmail(), usuario.getRole());
    }
}
