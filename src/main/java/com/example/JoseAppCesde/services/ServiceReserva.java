package com.example.JoseAppCesde.services;

import com.example.JoseAppCesde.dto.EspacioResponseDTO;
import com.example.JoseAppCesde.dto.ReservaRequestDTO;
import com.example.JoseAppCesde.dto.ReservaResponseDTO;
import com.example.JoseAppCesde.dto.UsuarioResponseDTO;
import com.example.JoseAppCesde.exception.BusinessException;
import com.example.JoseAppCesde.exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import com.example.JoseAppCesde.models.Espacio;
import com.example.JoseAppCesde.models.Reserva;
import com.example.JoseAppCesde.models.Usuario;
import com.example.JoseAppCesde.repository.IRepositoryEspacio;
import com.example.JoseAppCesde.repository.IRepositoryReserva;
import com.example.JoseAppCesde.repository.IRepositoryUsuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ServiceReserva {

    private static final LocalTime HORA_APERTURA = LocalTime.of(9, 0);
    private static final LocalTime HORA_CIERRE = LocalTime.of(22, 0);
    private static final long HORAS_MINIMAS_ENTRE_RESERVAS = 5;

    @Autowired
    private IRepositoryReserva repository;

    @Autowired
    private IRepositoryEspacio repositoryEspacio;

    @Autowired
    private IRepositoryUsuario repositoryUsuario;

    public List<ReservaResponseDTO> searchReservasDB() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public ReservaResponseDTO findReservaById(UUID id) {
        return toResponse(buscarOLanzar(id));
    }

    @Transactional
    public ReservaResponseDTO saveReservaDB(ReservaRequestDTO dataReserva) {
        Espacio espacio = buscarEspacioOLanzar(dataReserva.getEspacioId());
        Usuario usuario = buscarUsuarioOLanzar(dataReserva.getUsuarioId());

        validarReglasDeNegocio(dataReserva, null);

        Reserva reserva = new Reserva();
        reserva.setFecha(dataReserva.getFecha());
        reserva.setHora(dataReserva.getHora());
        reserva.setEspacio(espacio);
        reserva.setUsuario(usuario);
        return toResponse(repository.save(reserva));
    }

    @Transactional
    public ReservaResponseDTO editReservaDB(ReservaRequestDTO dataReserva, UUID id) {
        Reserva reserva = buscarOLanzar(id);
        Espacio espacio = buscarEspacioOLanzar(dataReserva.getEspacioId());
        Usuario usuario = buscarUsuarioOLanzar(dataReserva.getUsuarioId());

        validarReglasDeNegocio(dataReserva, id);

        reserva.setFecha(dataReserva.getFecha());
        reserva.setHora(dataReserva.getHora());
        reserva.setEspacio(espacio);
        reserva.setUsuario(usuario);
        return toResponse(repository.save(reserva));
    }

    private void validarReglasDeNegocio(ReservaRequestDTO dataReserva, UUID idReservaActual) {
        validarFecha(dataReserva.getFecha());
        validarHorario(dataReserva.getHora());
        validarDisponibilidadEspacio(dataReserva.getEspacioId(), dataReserva.getFecha(), dataReserva.getHora(), idReservaActual);
        validarUnicaReservaPorUsuario(dataReserva.getUsuarioId(), idReservaActual);
    }

    private void validarFecha(LocalDate fecha) {
        if (fecha.isBefore(LocalDate.now())) {
            throw new BusinessException("La fecha de la reserva no puede ser anterior a hoy");
        }
    }

    private void validarHorario(LocalTime hora) {
        if (hora.isBefore(HORA_APERTURA) || hora.isAfter(HORA_CIERRE)) {
            throw new BusinessException("Las reservas solo son validas entre las 9:00 a.m. y las 10:00 p.m.");
        }
    }

    private void validarDisponibilidadEspacio(UUID espacioId, LocalDate fecha, LocalTime hora, UUID idReservaActual) {
        List<Reserva> delMismoDia = repository.findByEspacioIdAndFecha(espacioId, fecha);
        for (Reserva existente : delMismoDia) {
            if (Objects.equals(existente.getId(), idReservaActual)) {
                continue;
            }
            long minutosDeDiferencia = Math.abs(Duration.between(existente.getHora(), hora).toMinutes());
            if (minutosDeDiferencia < HORAS_MINIMAS_ENTRE_RESERVAS * 60) {
                throw new BusinessException("Ese espacio ya tiene una reserva ese dia; debe haber al menos "
                        + HORAS_MINIMAS_ENTRE_RESERVAS + " horas de diferencia entre reservas");
            }
        }
    }

    private void validarUnicaReservaPorUsuario(UUID usuarioId, UUID idReservaActual) {
        boolean tieneOtraReserva = repository.findByUsuarioId(usuarioId).stream()
                .anyMatch(reserva -> !Objects.equals(reserva.getId(), idReservaActual));
        if (tieneOtraReserva) {
            throw new BusinessException("El usuario ya tiene una reserva activa; no puede tener mas de una");
        }
    }

    @Transactional
    public void deleteReservaDB(UUID id, UUID actuanteId, boolean esAdministrador) {
        Reserva reserva = buscarOLanzar(id);
        if (!esAdministrador && !reserva.getUsuario().getId().equals(actuanteId)) {
            throw new AccessDeniedException("Solo puedes eliminar tus propias reservas");
        }
        repository.deleteById(id);
    }

    private Reserva buscarOLanzar(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada"));
    }

    private Espacio buscarEspacioOLanzar(UUID id) {
        return repositoryEspacio.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Espacio no encontrado"));
    }

    private Usuario buscarUsuarioOLanzar(UUID id) {
        return repositoryUsuario.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    private ReservaResponseDTO toResponse(Reserva reserva) {
        EspacioResponseDTO espacioDTO = new EspacioResponseDTO(
                reserva.getEspacio().getId(), reserva.getEspacio().getName(),
                reserva.getEspacio().getDescription(), reserva.getEspacio().getPhoto(),
                reserva.getEspacio().getAforo());
        UsuarioResponseDTO usuarioDTO = new UsuarioResponseDTO(
                reserva.getUsuario().getId(), reserva.getUsuario().getName(),
                reserva.getUsuario().getEmail(), reserva.getUsuario().getRole());
        return new ReservaResponseDTO(reserva.getId(), reserva.getFecha(), reserva.getHora(), espacioDTO, usuarioDTO);
    }
}
