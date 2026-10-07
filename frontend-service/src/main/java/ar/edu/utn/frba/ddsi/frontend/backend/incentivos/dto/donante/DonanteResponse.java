package ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante;

import java.util.List;

public record DonanteResponse(
    Long id,
    String nombre,
    List<MisionCompletadaResponse> misiones
) {}
