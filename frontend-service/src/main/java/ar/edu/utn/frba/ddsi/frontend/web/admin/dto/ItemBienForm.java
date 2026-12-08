package ar.edu.utn.frba.ddsi.frontend.web.admin.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemBienForm {

  private Long idCategoria;

  @NotNull(message = "Debe seleccionar una subcategoría")
  private Long idSubcategoria;

  @NotBlank(message = "La descripción del bien es obligatoria")
  private String descripcion;

  @NotNull(message = "La cantidad es obligatoria")
  @Min(value = 1, message = "La cantidad mínima debe ser 1")
  private Integer cantidad = 1;

  @NotNull(message = "El largo es obligatorio")
  @Positive(message = "El largo debe ser un número positivo")
  private Double largo = 10.0;

  @NotNull(message = "El ancho es obligatorio")
  @Positive(message = "El ancho debe ser un número positivo")
  private Double ancho = 10.0;

  @NotNull(message = "La altura es obligatoria")
  @Positive(message = "La altura debe ser un número positivo")
  private Double altura = 10.0;

  @NotNull(message = "El peso es obligatorio")
  @Positive(message = "El peso debe ser un número positivo")
  private Double peso = 1.0;

  private Boolean esPerecedero = false;

  @FutureOrPresent(message = "La fecha de vencimiento no puede ser anterior a la fecha actual")
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate fechaVencimiento;

  private Boolean esUsable = true;

  private String condicion = "USADO";

  private String urlFoto;

  private String descripcionFoto;

  private MultipartFile archivoFoto;
}
