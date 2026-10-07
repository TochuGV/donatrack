package ar.edu.utn.frba.ddsi.logistica.dto.entrega;

import ar.edu.utn.frba.ddsi.logistica.dto.direccion.DireccionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.direccion.UbicacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medioContacto.ContactoDTO;

public record DonacionEntregaDTO(
    Long donacionId,
    ContactoDTO contactoDonante,
    ContactoDTO contactoEntidad,
    Long idDonanteHumano,
    Long idDonanteJuridico,
    Long idEntidad,
    UbicacionDTO ubicacion,
    DireccionDTO direccion,
    Double volumen,
    Double peso
) {}
