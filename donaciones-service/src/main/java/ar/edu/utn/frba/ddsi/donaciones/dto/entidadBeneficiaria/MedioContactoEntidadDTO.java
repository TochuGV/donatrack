package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;

public record MedioContactoEntidadDTO(
    String tipo,
    String valor,
    Boolean esPreferido
) {
}
