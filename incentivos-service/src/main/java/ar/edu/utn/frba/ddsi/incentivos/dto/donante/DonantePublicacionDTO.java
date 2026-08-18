package ar.edu.utn.frba.ddsi.incentivos.dto.donante;

public record DonantePublicacionDTO(
    Long idDonante,
    String usuario,
    String insignia,
    String descripcion,
    Integer nroMisionCompletada
) {}
