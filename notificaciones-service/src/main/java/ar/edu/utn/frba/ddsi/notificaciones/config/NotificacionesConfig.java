package ar.edu.utn.frba.ddsi.notificaciones.config;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.mocks.CorreoMock;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.mocks.SMSMock;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.mocks.WhatsAppMock;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.reales.CorreoReal;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.reales.SMSReal;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.reales.WhatsAppReal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificacionesConfig {
  @Value("${notificaciones.proveedor.whatsapp:mock}")
  private String proveedorWhatsApp;

  @Value("${notificaciones.proveedor.correo:mock}")
  private String proveedorCorreo;

  @Value("${notificaciones.proveedor.sms:mock}")
  private String proveedorSMS;

  @Bean
  public CanalNotificacion canalWhatsApp() {
    if ("real".equalsIgnoreCase(proveedorWhatsApp)) return new WhatsAppReal();
    return new WhatsAppMock();
  }

  @Bean
  public CanalNotificacion canalCorreo() {
    if ("real".equalsIgnoreCase(proveedorCorreo)) return new CorreoReal();
    return new CorreoMock();
  }

  @Bean
  public CanalNotificacion canalSMS() {
    if ("real".equalsIgnoreCase(proveedorSMS)) return new SMSReal();
    return new SMSMock();
  }
}