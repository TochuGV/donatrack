package ar.edu.utn.frba.ddsi.incentivos.dto.donante;

public record ReferenciaExternaDTO(
        Long id,
        String tipoDonante,
        String nombre,
        MedioContactoDTO medioContacto
) {
}
