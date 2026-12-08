package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta;

import java.time.LocalDateTime;

public record RegistroEstadoRutaDTO(
    String estadoRuta,
    LocalDateTime fechaInicio,
    LocalDateTime fechaFin
) {}
