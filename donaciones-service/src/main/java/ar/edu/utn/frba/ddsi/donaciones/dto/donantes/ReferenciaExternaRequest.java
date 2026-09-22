package ar.edu.utn.frba.ddsi.donaciones.dto.donantes;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;

public record ReferenciaExternaRequest(
        Long id,
        String tipoDonante,
        String nombre,
        MedioContactoDTO medioContacto
) {
}
