package ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;

import java.util.List;

public record PersonaHumanaUpdateRequestDTO(
          String nombre,
          String apellido,
          List<MedioContactoHumanoDTO> contactos
) {}
