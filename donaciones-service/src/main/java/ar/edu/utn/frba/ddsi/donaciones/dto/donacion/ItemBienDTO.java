package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

public record ItemBienDTO(
  // Datos obligatorios
  String descripcion,
  Integer cantidad,
  Long idSubcategoria,

  // Datos opcionales: Pueden venir nulos
  LocalDate fechaVencimiento,
  String estadoFisico,
  String urlFoto,
  String descripcionFoto
) {
}
