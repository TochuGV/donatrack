package ar.edu.utn.frba.ddsi.incentivos.dto.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;

public record DonantePublicacionDTO(
    Long idDonante,
    TipoDonante tipoDonante,
    String usuario,
    String insignia,
    String descripcion,
    Integer nroMisionCompletada
) {}
