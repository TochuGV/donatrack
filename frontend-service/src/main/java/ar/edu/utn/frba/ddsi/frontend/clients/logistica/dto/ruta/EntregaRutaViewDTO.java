package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta;

import java.util.List;

public record EntregaRutaViewDTO(
    Integer numeroParada,
    String entregaId,
    String entidadNombre,
    String direccionFormateada,
    String horaLlegadaFormateada,
    String estado,
    List<Long> donacionIds
) {}
