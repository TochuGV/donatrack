package ar.edu.utn.frba.ddsi.incentivos.dto.donante;


import java.time.LocalDate;

public record MisionCompletadaResponseDTO(
    String tipo,
    Integer cantidadObjetivo,
    LocalDate fechaCompletada,
    String insignia
) {}
