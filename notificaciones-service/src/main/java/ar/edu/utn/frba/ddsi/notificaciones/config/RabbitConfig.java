package ar.edu.utn.frba.ddsi.notificaciones.config;

import ar.edu.utn.frba.ddsi.common.events.QueueNames;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

  @Bean
  public Queue myQueue() {
    return new Queue(QueueNames.NOTIFICACIONES, true, false, false);
  }

  @Bean
  public SimpleMessageConverter converter() {
    SimpleMessageConverter converter = new SimpleMessageConverter();
    // Autorizamos específicamente las clases de este paquete para evitar la SecurityException
    converter.addAllowedListPatterns("ar.edu.utn.frba.ddsi.common.events.*");
    return converter;
  }
}
