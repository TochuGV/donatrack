package ar.edu.utn.frba.ddsi.incentivos.dto.callback;

public record CallbackRequestDTO(
    String estado,
    String detalle,
    String fecha
) {}
