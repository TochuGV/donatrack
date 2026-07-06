package ar.edu.utn.frba.ddsi.logistica.dto.entrega;

import ar.edu.utn.frba.ddsi.logistica.dto.direccion.DireccionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.direccion.UbicacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medioContacto.ContactoDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medioContacto.MedioContactoDTO;

public record DonacionEntregaDTO(
    Long donacionId,
    ContactoDTO contactoDonante,
    ContactoDTO contactoEntidad,
    UbicacionDTO ubicacion,
    DireccionDTO direccion,
    Double volumen,
    Double peso
) {
}
