package ar.edu.utn.frba.ddsi.frontend.logistica.dto.donacion;


import ar.edu.utn.frba.ddsi.frontend.logistica.dto.medida.MedidaDTO;
import ar.edu.utn.frba.ddsi.frontend.logistica.dto.medioContacto.ContactoDTO;

public record DonacionDTO(
    Long id,
    ContactoDTO contactoDonante,
    ContactoDTO contactoEntidad,
    MedidaDTO volumen,
    MedidaDTO peso,
    FotoDTO foto
) {}
