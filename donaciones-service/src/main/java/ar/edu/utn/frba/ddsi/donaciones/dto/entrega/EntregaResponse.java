package ar.edu.utn.frba.ddsi.donaciones.dto.entrega;

public record EntregaResponse(
    Long donacionId,
    String direccionEntidad,
    Double latitud,
    Double longitud,
    Double volumen,
    Double peso
) {
}
