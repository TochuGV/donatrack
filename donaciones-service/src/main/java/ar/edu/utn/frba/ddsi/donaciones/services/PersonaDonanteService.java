package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.*;

import java.util.List;

public interface PersonaDonanteService {
    List<DonanteResponseDTO> obtenerTodos();
    DonanteResponseDTO obtenerPorId(Long id);
    DonanteResponseDTO crearHumana(HumanaCreateRequestDTO request);
    DonanteResponseDTO crearJuridica(JuridicaCreateRequestDTO request);
    DonanteResponseDTO actualizarPorId(Long id, DonanteUpdateRequestDTO request);
    void darDeBajaPorId(Long id);
    //void procesarDonanteImportado(DonanteImportDTO donante)
}
