package ar.edu.utn.frba.ddsi.frontend.logistica.dto.camion;

/**
 * DTO de vista desacoplado para representar un camión en la capa Thymeleaf.
 * Todas las medidas y estados se resuelven y formatean en el backend en limpio
 * para evitar acoplamiento a enums o formatos en el HTML.
 */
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
