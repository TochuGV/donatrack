package ar.edu.utn.frba.ddsi.donaciones.dto.entrega;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;

public record ContactoEntregaDTO(
    String alias,
    MedioContactoDTO contacto
) {}
