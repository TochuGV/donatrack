package ar.edu.utn.frba.ddsi.incentivos.dto.donante;

public record MisionEnProgresoDTO(
    String tipo,
    Integer cantidadObjetivo,
    Double progreso
) {
}
