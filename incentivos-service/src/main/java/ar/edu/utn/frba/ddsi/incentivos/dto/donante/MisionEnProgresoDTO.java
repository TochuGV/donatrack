package ar.edu.utn.frba.ddsi.incentivos.dto.donante;

public record MisionEnProgresoDTO(
    String tipo,
    String nombre,
    String descripcion,
    Integer cantidadActual,
    Integer cantidadObjetivo,
    Double progreso
) {
}
