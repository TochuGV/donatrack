package ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante;

import java.time.LocalDate;

public record MisionCompletadaResponse(
    String tipo,
    Integer cantidadObjetivo,
    LocalDate fechaCompletada,
    String insignia
) {}
