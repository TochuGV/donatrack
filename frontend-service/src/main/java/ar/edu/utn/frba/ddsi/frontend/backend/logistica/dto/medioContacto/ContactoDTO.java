package ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.medioContacto;

public record ContactoDTO(
  Long id,
  String tipoContacto,
  String alias,
  MedioContactoDTO contacto
) {}
