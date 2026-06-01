package ar.edu.utn.frba.ddsi.incentivos.dto.donante;

import java.util.List;

public record DonanteResponseDTO(
    Long id,
    String nombre,
    List<MisionCompletadaResponseDTO> misiones
) {}
