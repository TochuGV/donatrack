package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante;

import java.time.LocalDateTime;

public record RegistroPublicacionDTO(
    boolean publicada,
    Long id,
    String redSocial,
    String contenido,
    String descripcion,
    LocalDateTime fechaPublicacion
) {}
