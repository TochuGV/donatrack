package ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion;

public record CamionDTO(
    String id,
    String patente,
    String choferNombreCompleto,
    String choferNombre,
    String choferApellido,
    String volumenFormateado,
    String cargaFormateada,
    String alturaFormateada,
    boolean disponible,
    String estadoTexto,
    Double volumenValor,
    Double cargaValor,
    Double alturaValor,
    String rutaAsignadaId,
    String rutaAsignadaDestino
) {}
