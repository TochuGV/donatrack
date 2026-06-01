package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;


public record RepresentanteDTO(
    String nombre,
    String apellido,
    MedioContactoEntidadDTO medioDeContacto
) {
}