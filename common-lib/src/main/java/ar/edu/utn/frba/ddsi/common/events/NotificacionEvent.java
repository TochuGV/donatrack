package ar.edu.utn.frba.ddsi.common.events;

import java.io.Serializable;

public record NotificacionEvent(
    String alias,
    String tipoContacto,
    String valorContacto,
    String mensaje
) implements Serializable {}