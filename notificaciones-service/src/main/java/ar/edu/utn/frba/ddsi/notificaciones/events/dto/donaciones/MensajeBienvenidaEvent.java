package ar.edu.utn.frba.ddsi.notificaciones.events.dto.donaciones;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.DestinatarioEvent;

public record MensajeBienvenidaEvent(
        DestinatarioEvent destinatario,
        String nombre,
        String contrasenia
) {}
