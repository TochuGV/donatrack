package ar.edu.utn.frba.ddsi.notificaciones.mappers;

import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioDTO;
import ar.edu.utn.frba.ddsi.notificaciones.dto.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.dto.RegistroEstadoNotificacionDTO;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.RegistroEstadoNotificacion;
import org.springframework.stereotype.Component;

@Component
public class NotificacionMapper {

  public NotificacionResponse toResponse(Notificacion notificacion) {
    return new NotificacionResponse(
      notificacion.getId(),
      this.toDTO(notificacion.getDestinatario()),
      notificacion.getMensaje(),
      notificacion.getFechaCreacion(),
      notificacion.obtenerHistorialEstadosNotificacion().stream().map(this::toDTO).toList()
    );
  }

  public DestinatarioDTO toDTO(Destinatario destinatario) {
    return new DestinatarioDTO(
      destinatario.getId().getTipoDestinatario().toString(),
      destinatario.getId().getId(),
      destinatario.getAlias(),
      this.toDTO(destinatario.getMedioContacto())
    );
  }

  public RegistroEstadoNotificacionDTO toDTO(RegistroEstadoNotificacion registro) {
    return new RegistroEstadoNotificacionDTO(
      registro.getId(),
      registro.getEstado().toString(),
      registro.getFechaInicio(),
      registro.getFechaFin(),
      registro.getMotivo()
    );
  }

  public MedioContactoDTO toDTO(MedioContacto medioContacto) {
    return new MedioContactoDTO(
      medioContacto.getTipo().toString(),
      medioContacto.getValor()
    );
  }
}
