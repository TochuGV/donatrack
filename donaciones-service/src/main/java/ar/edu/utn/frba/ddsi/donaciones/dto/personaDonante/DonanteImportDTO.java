package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

public record DonanteImportDTO(
        String tipoPersona,
        String tipoDoc,
        String documento,
        String nombre,
        String email,
        String telefono
) {
}
