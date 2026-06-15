package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.mock;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.ResultadoEnvio;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "notificaciones.proveedor.whatsapp", havingValue = "mock", matchIfMissing = true)
@RequiredArgsConstructor
public class MockWhatsAppAdapter implements CanalNotificacion {
  private final MockConnector adaptee;

  @Override
  public ResultadoEnvio contactar(Notificacion notificacion) {
    adaptee.simularEnvio(notificacion);
    return ResultadoEnvio.exito();
  }

  @Override
  public TipoMedioContacto obtenerTipoMedioContacto() {
    return TipoMedioContacto.WHATSAPP;
  }
}
