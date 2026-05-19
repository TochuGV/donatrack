package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

public record MedioContactoDTO(
        String tipo,
        String valor,
        boolean esPreferido
) {}
