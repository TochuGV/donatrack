package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.CorreoEstrategia;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.MedioContactoEstrategia;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.SMSEstrategia;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.WhatsappEstrategia;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificadorService;

public class NotificadorServiceImpl implements NotificadorService {

  private MedioContactoEstrategia obtenerEstrategia(String tipo) {
    return switch (tipo.toUpperCase()) {
      case "CORREO" -> new CorreoEstrategia();
      case "WHATSAPP" -> new WhatsappEstrategia();
      case "SMS" -> new SMSEstrategia();
      default -> throw new IllegalArgumentException("Medio no soportado: " + tipo);
    };
  }

  @Override
  public void enviarNotificacion(String destino, String mensaje, String tipoMedio) {
    Notificacion notificacion = new Notificacion(destino, mensaje);

    try {
      MedioContactoEstrategia estrategia = obtenerEstrategia(tipoMedio);
      estrategia.contactar(destino, mensaje);

      // TODO: aca como esta simulado no deberia de fallar nunca, pero en un futuro habra un condicional.
      notificacion.marcarComoCompletada();

    } catch (Exception e) {
      notificacion.marcarComoFallida();
      System.err.println("Error al notificar: " + e.getMessage());
    }
  }
  // TODO: luego la notificacion se deberia guardar para que perdure en el tiempo
}

