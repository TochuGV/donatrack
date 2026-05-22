package ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana;

import java.util.List;

public record PersonaHumanaUpdateRequestDTO(
          String nombre,
          String apellido,
          List<MedioContactoHumanoDTO> contactos
) {}