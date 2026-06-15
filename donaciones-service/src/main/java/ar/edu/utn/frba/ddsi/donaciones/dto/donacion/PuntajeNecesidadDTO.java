package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

public record PuntajeNecesidadDTO(
    Long idNecesidad,
    String nombreEntidadBeneficiaria,
    Double puntaje,
    Integer puesto
) {}
