package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante;

import java.util.List;

public record DonanteResponse(
    Long id,
    String nombre,
    List<MisionCompletadaResponse> misiones
) {}
