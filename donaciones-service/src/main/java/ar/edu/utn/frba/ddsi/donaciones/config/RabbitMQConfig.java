package ar.edu.utn.frba.ddsi.donaciones.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig {

  @Value("${donatrack.events.queues.importacion-lotes:importacion.lotes.queue}")
  private String importacionLotesQueueName;

  @Value("${donatrack.events.routing-keys.importacion-lotes:importacion.lote}")
  private String importacionLotesRoutingKey;

  @Bean
  public DirectExchange eventosExchange(@Value("${donatrack.events.exchange}") String name) {
    return new DirectExchange(name, true, false);
  }

  @Bean
  public Queue importacionLotesQueue() {
    return QueueBuilder.durable(importacionLotesQueueName).build();
  }

  @Bean
  public Binding importacionLotesBinding(Queue importacionLotesQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(importacionLotesQueue).to(eventosExchange).with(importacionLotesRoutingKey);
  }

  @Bean
  public MessageConverter jsonMessageConverter() {
    return new JacksonJsonMessageConverter();
  }

  @Bean
  public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
    RabbitTemplate template = new RabbitTemplate(connectionFactory);
    template.setMessageConverter(messageConverter);
    template.setObservationEnabled(true);
    return template;
  }
}
