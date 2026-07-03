package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.adapters.WhatsAppAdapter;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CanalWhatsApp implements CanalNotificacion {
  private final WhatsAppAdapter adapter;

  @Override
  public ResultadoEnvio contactar(Notificacion notificacion) {
    return adapter.enviarWhatsApp(notificacion);
  }

  @Override
  public TipoMedioContacto obtenerTipoMedioContacto() {
    return TipoMedioContacto.WHATSAPP;
  }
}
