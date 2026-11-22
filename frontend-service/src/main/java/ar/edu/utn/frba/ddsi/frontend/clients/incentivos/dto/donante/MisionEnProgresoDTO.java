package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante;

public record MisionEnProgresoDTO(
    String nombre,
    String descripcion,
    Integer cantidadActual,
    Integer cantidadObjetivo,
    Double progreso
) {
}
