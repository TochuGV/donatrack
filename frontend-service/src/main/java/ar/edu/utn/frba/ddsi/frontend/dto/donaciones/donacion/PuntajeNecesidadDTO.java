package ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion;

public record PuntajeNecesidadDTO(
    Long idNecesidad,
    String nombreEntidadBeneficiaria,
    Double puntaje
) {}
