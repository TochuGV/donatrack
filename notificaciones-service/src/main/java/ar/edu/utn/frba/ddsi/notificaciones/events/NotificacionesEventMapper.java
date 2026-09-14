package ar.edu.utn.frba.ddsi.notificaciones.events;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.DestinatarioEvent;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.MedioContactoEvent;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import org.springframework.stereotype.Component;

@Component
public class NotificacionesEventMapper {
  public Destinatario toEntity(DestinatarioEvent dto) {
    return new Destinatario(
            TipoDestinatario.valueOf(dto.tipoDestinatario()),
            dto.id(),
            dto.alias(),
            toEntity(dto.medioContacto()));
  }

  private MedioContacto toEntity(MedioContactoEvent dto) {
    return new MedioContacto(TipoMedioContacto.valueOf(dto.tipo()), dto.valor());
  }
}
