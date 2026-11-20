package ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.List;

public record PersonaHumanaCreateRequest(
    @NotBlank(message = "Se debe especificar el nombre de la persona")
    String nombre,
    @NotBlank(message = "Se debe especificar el apellido de la persona")
    String apellido,
    @NotNull(message = "Se debe especificar el documento de la persona")
    @Valid
    DocumentoDTO documento,
    @NotNull(message = "Se debe especificar los contactos de la persona")
    @Valid
    List<MedioContactoHumanoDTO> contactos,
    @NotNull(message = "Se debe especificar al direccion de la persona")
    @Valid
    DireccionDTO direccion,
    @NotBlank(message = "Se debe especificar el genero de la persona")
    @Pattern(regexp = "^(MASCULINO|FEMENINO|OTRO)$",
      message = "El genero enviado no es válido")
    String genero,
    @PastOrPresent(message = "La fecha de nacimiento no puede ser posterior a la fecha actual")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    LocalDate fechaNacimiento
) {}