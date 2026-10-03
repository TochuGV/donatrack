package ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaHumana;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaDonante.DocumentoDTO;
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