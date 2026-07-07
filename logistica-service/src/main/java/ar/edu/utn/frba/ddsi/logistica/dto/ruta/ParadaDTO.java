package ar.edu.utn.frba.ddsi.logistica.dto.ruta;

import java.time.LocalDateTime;

public record ParadaDTO(
    Integer numero,
    LocalDateTime horaDeLlegada,
    Long idEntregaAsociada
) {}
