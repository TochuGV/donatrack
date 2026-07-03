package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.adapters.SMSAdapter;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CanalSMS implements CanalNotificacion {
  private final SMSAdapter adapter;

  @Override
  public ResultadoEnvio contactar(Notificacion notificacion) {
    return adapter.enviarSMS(notificacion);
  }

  @Override
  public TipoMedioContacto obtenerTipoMedioContacto() {
    return TipoMedioContacto.SMS;
  }
}
