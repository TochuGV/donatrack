package ar.edu.utn.frba.ddsi.logistica.dto.ruta;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaResponse;
import java.time.LocalDateTime;

public record ParadaDTO(
    Integer numero,
    LocalDateTime horaDeLlegada,
    EntregaResponse EntregaAsociada
) {}
