package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante;

public record MisionEnProgresoDTO(
    String tipo,
    String descripcion,
    Integer cantidadObjetivo,
    Double progreso
) {
}
