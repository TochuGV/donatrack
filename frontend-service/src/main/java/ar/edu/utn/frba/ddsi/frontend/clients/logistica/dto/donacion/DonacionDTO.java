package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.donacion;


import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.medida.MedidaDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.medioContacto.ContactoDTO;

public record DonacionDTO(
    Long id,
    ContactoDTO contactoDonante,
    ContactoDTO contactoEntidad,
    MedidaDTO volumen,
    MedidaDTO peso,
    FotoDTO foto
) {}
