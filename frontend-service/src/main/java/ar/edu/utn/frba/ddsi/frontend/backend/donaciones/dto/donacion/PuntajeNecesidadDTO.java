package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion;

public record PuntajeNecesidadDTO(
    Long idNecesidad,
    String nombreEntidadBeneficiaria,
    Double puntaje
) {}
