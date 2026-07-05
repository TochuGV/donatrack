package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;


// Se mantiene este DTO por posibles futuros cambios de estructura de direccion, aunque sea un solo atributo
public record DireccionDTO (
    String calle,
    Integer altura,
    String ciudad,
    String provincia,
    String pais
) {
}
