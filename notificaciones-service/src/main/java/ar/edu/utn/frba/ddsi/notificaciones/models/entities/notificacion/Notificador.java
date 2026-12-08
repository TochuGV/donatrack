package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.ResultadoEnvio;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class Notificador {
  private final List<CanalNotificacion> canales;
  private final MeterRegistry meterRegistry;

  public Notificacion enviarNotificacion(Destinatario destinatario, String mensaje) {
    Notificacion notificacion = new Notificacion(destinatario, mensaje);
    TipoMedioContacto tipoMedio = destinatario.getMedioContacto().getTipo();

    try {
      CanalNotificacion canal = obtenerCanalNotificacion(tipoMedio);
      ResultadoEnvio resultado = canal.contactar(notificacion);
      procesarResultado(notificacion, resultado, tipoMedio);
    } catch (Exception error) {
      notificacion.marcarComoFallida("Hubo un error interno inesperado: " + error.getMessage());
      this.meterRegistry.counter("donatrack.notificaciones.enviadas",
        "canal", tipoMedio.name(),
        "resultado", "fallida").increment();
      log.error("Error inesperado enviando notificación | canal={} destinatario={} mensaje={}",
        tipoMedio, destinatario.getAlias(), error.getMessage(), error);
    }

    return notificacion;
  }

  public List<Notificacion> enviarNotificaciones(List<Destinatario> destinatarios, String mensaje) {
    List<Notificacion> resultados = new ArrayList<>();

    if (destinatarios == null || destinatarios.isEmpty()) return resultados;

    for (Destinatario destinatario : destinatarios) {
      Notificacion resultado = this.enviarNotificacion(destinatario, mensaje);
      resultados.add(resultado);
    }

    return resultados;
  }

  private CanalNotificacion obtenerCanalNotificacion(TipoMedioContacto tipo) {
    return canales.stream()
      .filter(canal -> canal.obtenerTipoMedioContacto() == tipo)
      .findFirst()
      .orElseThrow(() -> new IllegalArgumentException("No hay un adaptador configurado para: " + tipo));
  }

  private void procesarResultado(Notificacion notificacion, ResultadoEnvio resultado, TipoMedioContacto tipoMedio) {
    if (resultado.exitoso()) {
      notificacion.marcarComoEnviada();
      this.meterRegistry.counter("donatrack.notificaciones.enviadas",
        "canal", tipoMedio.name(),
        "resultado", "exitosa").increment();
      log.info("Notificación enviada | canal={} destinatario={} resultado=exitosa",
        tipoMedio, notificacion.getDestinatario().getAlias());
    } else {
      notificacion.marcarComoFallida(resultado.motivoFalla());
      this.meterRegistry.counter("donatrack.notificaciones.enviadas",
        "canal", tipoMedio.name(),
        "resultado", "fallida").increment();
      log.warn("Notificación fallida | canal={} destinatario={} resultado=fallida motivo={}",
        tipoMedio, notificacion.getDestinatario().getAlias(), resultado.motivoFalla());
    }
  }
}