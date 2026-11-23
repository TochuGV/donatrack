package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ItemBienDTO(
    // Datos obligatorios
    @NotBlank(message = "Se debe especificar una descripcion")
    String descripcion,
    @NotNull(message = "Se debe especificar una cantidad")
    @Min(value = 1, message = "La cantidad mínima debe ser 1")
    Integer cantidad,
    @NotNull(message = "Se debe especificar una subcategoria")
    Long idSubcategoria,
    @NotNull(message = "Se debe especificar un largo")
    @Positive(message = "El largo debe ser un número positivo")
    Double largo,
    @NotNull(message = "Se debe especificar un ancho")
    @Positive(message = "El ancho debe ser un número positivo")
    Double ancho,
    @NotNull(message = "Se debe especificar una altura")
    @Positive(message = "La altura debe ser un número positivo")
    Double altura,
    @NotNull(message = "Se debe especificar un peso")
    @Positive(message = "El peso debe ser un número positivo")
    Double peso,
    // Datos opcionales: Pueden venir nulos
    @FutureOrPresent(message = "La fecha de vencimiento no puede ser anterior a la fecha actual")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    LocalDate fechaDeVencimiento,
    String estadoFisico,
    @Size(max = 100, message = "La referencia de la foto no puede superar los 100 caracteres")
    String urlFoto, // FIXME: Encapsular estos últimos dos atributos en 'FotoDTO'.
    String descripcionFoto
) {
}
