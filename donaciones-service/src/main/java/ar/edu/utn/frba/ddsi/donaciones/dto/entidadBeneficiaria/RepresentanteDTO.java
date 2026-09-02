package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;


import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;

public record RepresentanteDTO(
    String nombre,
    String apellido,
    MedioContactoDTO medioDeContacto
) {
}