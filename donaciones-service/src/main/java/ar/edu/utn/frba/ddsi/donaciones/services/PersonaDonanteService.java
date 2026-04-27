package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.*;

import java.util.List;

public interface PersonaDonanteService {
    List<DonanteResponseDTO> obtenerTodos();
    DonanteResponseDTO obtenerPorId(Long id);
    DonanteResponseDTO crear(HumanaCreateRequestDTO request);
    DonanteResponseDTO crear(JuridicaCreateRequestDTO request);
    DonanteResponseDTO crear(DonanteImportDTO request);
    DonanteResponseDTO actualizarPorId(Long id, HumanaUpdateRequestDTO request);
    DonanteResponseDTO actualizarPorId(Long id, JuridicaUpdateRequestDTO request);
    void eliminarPorId(Long id);
    void procesarDonanteImportado(DonanteImportDTO donante);
}
