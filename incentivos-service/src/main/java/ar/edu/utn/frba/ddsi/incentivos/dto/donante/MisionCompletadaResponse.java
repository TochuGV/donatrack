package ar.edu.utn.frba.ddsi.incentivos.dto.donante;


import java.time.LocalDate;

public record MisionCompletadaResponse(
    String tipo,
    String nombre,
    Integer cantidadObjetivo,
    LocalDate fechaCompletada,
    String insignia
) {}
