package ar.edu.utn.frba.ddsi.donaciones.dto.entidad;


import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;

public record RepresentanteDTO(
    String nombre,
    String apellido,
    MedioContactoDTO medioDeContacto
) {
}
