package ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;

import java.util.List;

public record PersonaHumanaResponseDTO(
        Long id,
        String nombre,
        String apellido,
        DocumentoDTO documento,
        List<MedioContactoDTO> contactos
) {}