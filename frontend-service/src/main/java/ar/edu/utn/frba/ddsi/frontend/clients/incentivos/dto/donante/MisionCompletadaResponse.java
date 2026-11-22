package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante;

import java.time.LocalDate;

public record MisionCompletadaResponse(
    String nombre,
    Integer cantidadObjetivo,
    LocalDate fechaCompletada,
    String insignia
) {}
