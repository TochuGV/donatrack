package ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana;

public record MedioContactoHumanoDTO(
        String tipo,
        String valor,
        boolean esPreferido
) {}