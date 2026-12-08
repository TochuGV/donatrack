package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta;

import java.util.List;

public record RutaViewDTO(
    String id,
    String camionPatente,
    String choferNombreCompleto,
    int cantidadParadas,
    int cantidadDonaciones,
    String distanciaFormateada,
    String duracionFormateada,
    String horarioEstimado,
    String estado,
    String estadoTexto,
    String primerDestino,
    List<EntregaRutaViewDTO> entregas
) {}
