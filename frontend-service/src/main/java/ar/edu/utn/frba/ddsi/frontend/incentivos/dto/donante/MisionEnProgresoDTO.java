package ar.edu.utn.frba.ddsi.frontend.incentivos.dto.donante;

public record MisionEnProgresoDTO(
    String tipo,
    Integer cantidadObjetivo,
    Double progreso
) {
}
