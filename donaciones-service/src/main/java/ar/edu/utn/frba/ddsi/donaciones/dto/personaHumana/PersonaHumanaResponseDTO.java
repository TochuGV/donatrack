package ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;

import java.time.LocalDate;
import java.util.List;

public record PersonaHumanaResponseDTO(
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