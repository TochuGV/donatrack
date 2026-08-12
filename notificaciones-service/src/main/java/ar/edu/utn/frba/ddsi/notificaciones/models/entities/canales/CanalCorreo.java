package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.adapters.CorreoAdapter;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CanalCorreo implements CanalNotificacion {
  private final CorreoAdapter adapter;

  @Override
  public ResultadoEnvio contactar(Notificacion notificacion) {
    return adapter.enviarCorreo(notificacion);
  }

  @Override
  public TipoMedioContacto obtenerTipoMedioContacto() {
    return TipoMedioContacto.CORREO;
  }
}
