package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

public record ItemBienDTO(
  // Datos obligatorios
  String descripcion,
  Integer cantidad,
  Long idSubcategoria,
  String unidadDeMedida,
  // Datos opcionales: Pueden venir nulos
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
  LocalDate fechaDeVencimiento,
  String estadoFisico,
  String urlFoto,
  String descripcionFoto
) {
}
