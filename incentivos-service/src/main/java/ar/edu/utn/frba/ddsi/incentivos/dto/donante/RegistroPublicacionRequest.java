package ar.edu.utn.frba.ddsi.incentivos.dto.donante;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public record RegistroPublicacionRequest(
    @NotBlank(message = "Se debe especificar la red social")
    String redSocial,
    @NotBlank(message = "Se debe especificar el contenido de la publicación")
    String contenido,
    String descripcion,
    LocalDateTime fechaPublicacion
) {}
