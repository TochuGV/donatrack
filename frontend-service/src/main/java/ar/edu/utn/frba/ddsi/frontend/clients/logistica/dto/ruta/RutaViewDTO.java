package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta;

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
