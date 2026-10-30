package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.MedioContactoHumanoDTO;

import java.util.List;

public record DonanteActivacionResponse(
    boolean encontrado,
    String tipo,
    Long donanteId,
    boolean tieneUsuario,
    String nombre,
    String apellido,
    String razonSocial,
    String tipoDocumento,
    String numeroDocumento,
    List<MedioContactoHumanoDTO> mediosContacto
) {
}
