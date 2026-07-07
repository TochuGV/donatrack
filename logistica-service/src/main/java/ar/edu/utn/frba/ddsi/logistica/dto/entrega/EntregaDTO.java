package ar.edu.utn.frba.ddsi.logistica.dto.entrega;

import ar.edu.utn.frba.ddsi.logistica.dto.direccion.DireccionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.direccion.UbicacionDTO;

public record EntregaDTO(
    String id,
    UbicacionDTO ubicacion,
    DireccionDTO direccion,
    Double peso,
    Double volumen
) {
}
