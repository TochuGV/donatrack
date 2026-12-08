package ar.edu.utn.frba.ddsi.incentivos.dto.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import java.util.List;

public record DonanteResponse(
    Long id,
    TipoDonante tipoDonante,
    String nombre,
    List<MisionCompletadaResponse> misiones
) {}
