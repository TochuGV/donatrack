package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.events.dto.LoteImportacionEvent;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ImportacionPublisher {

  private final RabbitTemplate rabbitTemplate;
  private final String exchange;
  private final String routingKey;

  public ImportacionPublisher(
      RabbitTemplate rabbitTemplate,
      @Value("${donatrack.events.exchange}") String exchange,
      @Value("${donatrack.events.routing-keys.importacion-lotes:importacion.lote}") String routingKey
  ) {
    this.rabbitTemplate = rabbitTemplate;
    this.exchange = exchange;
    this.routingKey = routingKey;
  }

  public void publicarLote(LoteImportacionEvent evento) {
    try {
      this.rabbitTemplate.convertAndSend(exchange, routingKey, evento);
      log.debug("Lote de importación publicado en RabbitMQ | importacionId={} lote={} registros={}",
          evento.importacionId(), evento.numeroLote(), evento.filas() != null ? evento.filas().size() : 0);
    } catch (AmqpException e) {
      log.error("Error enviando lote de importación a RabbitMQ | importacionId={} lote={}",
          evento.importacionId(), evento.numeroLote(), e);
      throw new ServiceUnavailableException("Hubo un error enviando el lote de importación a RabbitMQ: ", e);
    }
  }
}
