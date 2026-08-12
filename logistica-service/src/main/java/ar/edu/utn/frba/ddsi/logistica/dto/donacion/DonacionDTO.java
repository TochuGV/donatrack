package ar.edu.utn.frba.ddsi.logistica.dto.donacion;

import ar.edu.utn.frba.ddsi.logistica.dto.medida.MedidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medioContacto.ContactoDTO;

public record DonacionDTO(
    Long donacionId,
    ContactoDTO contactoDonante,
    ContactoDTO contactoEntidad,
    MedidaDTO volumen,
    MedidaDTO peso,
    FotoDTO foto
) {}
