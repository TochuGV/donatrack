package ar.edu.utn.frba.ddsi.frontend.web.publico.dto;

public record EntidadMapaViewDTO(
    Long id,
    String nombre,
    String direccion,
    String localidad,
    Double lat,
    Double lng
) {
}
