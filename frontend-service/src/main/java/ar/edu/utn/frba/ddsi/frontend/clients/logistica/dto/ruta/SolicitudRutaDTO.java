package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta;

// DTO para solicitudes de generación de ruta pendientes
public record SolicitudRutaDTO(
    String requestId,
    String fechaHoraFormateada,
    String estado
) {}
