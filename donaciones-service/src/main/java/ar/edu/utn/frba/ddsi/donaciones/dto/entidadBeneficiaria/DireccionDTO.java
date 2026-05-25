package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;

public record DireccionDTO (
  String pais,
  String provincia, // Provincia
  String ciudad, // Ciudad
  String calle, // Calle
  Integer altura,
  Integer piso,
  String departamento,
  String codigoPostal
){}
