package ar.edu.utn.frba.ddsi.frontend.logistica.dto.ruta;

/* DTO desacoplado para representar una ruta del día en Thymeleaf
sin acoplar enums de estado ni unidades de medida. */

public record RutaViewDTO(
    String id,
    String camionPatente,
    String choferNombreCompleto,
    int cantidadParadas,
    String distanciaFormateada,
    String duracionFormateada,
    String horarioEstimado,
    String estado,
    String estadoTexto,
    String primerDestino
) {}
