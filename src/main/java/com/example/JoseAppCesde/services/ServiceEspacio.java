package com.example.JoseAppCesde.services;

import com.example.JoseAppCesde.dto.EspacioRequestDTO;
import com.example.JoseAppCesde.dto.EspacioResponseDTO;
import com.example.JoseAppCesde.exception.ResourceNotFoundException;
import com.example.JoseAppCesde.models.Espacio;
import com.example.JoseAppCesde.repository.IRepositoryEspacio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ServiceEspacio {

    @Autowired
    private IRepositoryEspacio repository;

    public List<EspacioResponseDTO> searchEspaciosDB() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public EspacioResponseDTO findEspacioById(UUID id) {
        return toResponse(buscarOLanzar(id));
    }

    @Transactional
    public EspacioResponseDTO saveEspacioDB(EspacioRequestDTO dataEspacio) {
        Espacio espacio = new Espacio();
        espacio.setName(dataEspacio.getNombre());
        espacio.setDescription(dataEspacio.getDescripcion());
        espacio.setPhoto(dataEspacio.getFoto());
        espacio.setAforo(dataEspacio.getAforo());
        return toResponse(repository.save(espacio));
    }

    @Transactional
    public EspacioResponseDTO editEspacioDB(EspacioRequestDTO dataEspacio, UUID id) {
        Espacio espacio = buscarOLanzar(id);
        espacio.setName(dataEspacio.getNombre());
        espacio.setDescription(dataEspacio.getDescripcion());
        espacio.setPhoto(dataEspacio.getFoto());
        espacio.setAforo(dataEspacio.getAforo());
        return toResponse(repository.save(espacio));
    }

    @Transactional
    public void deleteEspacioDB(UUID id) {
        buscarOLanzar(id);
        repository.deleteById(id);
    }

    private Espacio buscarOLanzar(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Espacio no encontrado"));
    }

    private EspacioResponseDTO toResponse(Espacio espacio) {
        return new EspacioResponseDTO(espacio.getId(), espacio.getName(), espacio.getDescription(),
                espacio.getPhoto(), espacio.getAforo());
    }
}
