package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TipoMedioContacto;

public record MedioContactoDTO(
    TipoMedioContacto tipo,
    String valor
) {
}