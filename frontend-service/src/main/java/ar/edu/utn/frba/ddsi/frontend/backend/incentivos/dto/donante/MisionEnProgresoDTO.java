package ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante;

public record MisionEnProgresoDTO(
    String tipo,
    Integer cantidadObjetivo,
    Double progreso
) {
}
