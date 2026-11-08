package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.smtp;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SmtpConnector {
  private final JavaMailSender mailSender;

  @Value("${spring.mail.username}")
  private String emailOrigen;

  public boolean enviarCorreo(String destino, String mensaje) {
    try {
      SimpleMailMessage mail = new SimpleMailMessage();
      mail.setFrom(emailOrigen);
      mail.setTo(destino);
      mail.setSubject("Nueva notificación - DonaTrack");
      mail.setText(mensaje);

      mailSender.send(mail);
      return true;
    } catch (Exception e) {
      throw new RuntimeException("Hubo un error en el envío por SMTP: " + e.getMessage());
    }
  }
}