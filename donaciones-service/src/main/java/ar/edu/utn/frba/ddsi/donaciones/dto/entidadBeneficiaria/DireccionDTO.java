package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;


public record DireccionDTO (
    String calle,
    Integer altura,
    String ciudad,
    String provincia,
    String pais
) {
}
