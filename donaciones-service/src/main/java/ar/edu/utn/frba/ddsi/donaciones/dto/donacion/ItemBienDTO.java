package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

public record ItemBienDTO(
  // Datos obligatorios
  @NotBlank(message = "Se debe especificar una descripcion")
  String descripcion,
  @NotNull(message = "Se debe especificar una cantidad")
  Integer cantidad,
  @NotNull(message = "Se debe especificar una subcategoria")
  Long idSubcategoria,
  @NotBlank(message = "Se debe especificar una Unidad De Medida")
  String unidadDeMedida,
  // Datos opcionales: Pueden venir nulos
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
  LocalDate fechaDeVencimiento,
  String estadoFisico,
  String urlFoto,
  String descripcionFoto
) {
}
