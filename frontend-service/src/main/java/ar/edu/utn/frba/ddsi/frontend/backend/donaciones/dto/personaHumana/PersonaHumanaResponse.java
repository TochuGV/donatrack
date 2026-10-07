package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaHumana;

import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaDonante.DocumentoDTO;
import java.time.LocalDate;
import java.util.List;

public record PersonaHumanaResponse(
        Long id,
        String nombre,
        String apellido,
        DocumentoDTO documento,
        List<MedioContactoHumanoDTO> contactos,
        DireccionDTO direccion,
        UbicacionDTO ubicacion,
        String genero,
        LocalDate fechaNacimiento
) {}