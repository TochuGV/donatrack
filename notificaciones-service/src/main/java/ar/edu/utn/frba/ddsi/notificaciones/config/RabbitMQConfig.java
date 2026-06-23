package ar.edu.utn.frba.ddsi.notificaciones.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig {

  @Value("${donatrack.events.exchange}")
  private String exchangeName;

  @Value("${donatrack.events.queues.inactividad}")
  private String inactividadQueueName;

  @Value("${donatrack.events.queues.asignacion-entidad}")
  private String asignacionEntidadQueueName;

  @Value("${donatrack.events.queues.asignacion-donante}")
  private String asignacionDonanteQueueName;

  @Value("${donatrack.events.queues.mision-cumplida}")
  private String misionCumplidaQueueName;

  @Value("${donatrack.events.queues.cambio-categoria}")
  private String cambioCategoriaQueueName;

  @Value("${donatrack.events.routing-keys.inactividad}")
  private String inactividadRoutingKey;

  @Value("${donatrack.events.routing-keys.asignacion-entidad}")
  private String asignacionEntidadRoutingKey;

  @Value("${donatrack.events.routing-keys.asignacion-donante}")
  private String asignacionDonanteRoutingKey;

  @Value("${donatrack.events.routing-keys.mision-cumplida}")
  private String misionCumplidaRoutingKey;

  @Value("${donatrack.events.routing-keys.cambio-categoria}")
  private String cambioCategoriaRoutingKey;

  @Bean
  public DirectExchange eventosExchange() {
    return new DirectExchange(exchangeName, true, false);
  }

  @Bean
  public Queue inactividadQueue() {
    return QueueBuilder.durable(inactividadQueueName).build();
  }

  @Bean
  public Queue asignacionEntidadQueue() {
    return QueueBuilder.durable(asignacionEntidadQueueName).build();
  }

  @Bean
  public Queue asignacionDonanteQueue() {
    return QueueBuilder.durable(asignacionDonanteQueueName).build();
  }

  @Bean
  public Queue misionCumplidaQueue() {
    return QueueBuilder.durable(misionCumplidaQueueName).build();
  }

  @Bean
  public Queue cambioCategoriaQueue() {
    return QueueBuilder.durable(cambioCategoriaQueueName).build();
  }

  @Bean
  public Binding inactividadBinding(Queue inactividadQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(inactividadQueue).to(eventosExchange).with(inactividadRoutingKey);
  }

  @Bean
  public Binding asignacionEntidadBinding(Queue asignacionEntidadQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(asignacionEntidadQueue).to(eventosExchange).with(asignacionEntidadRoutingKey);
  }

  @Bean
  public Binding asignacionDonanteBinding(Queue asignacionDonanteQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(asignacionDonanteQueue).to(eventosExchange).with(asignacionDonanteRoutingKey);
  }

  @Bean
  public Binding misionCumplidaBinding(Queue misionCumplidaQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(misionCumplidaQueue).to(eventosExchange).with(misionCumplidaRoutingKey);
  }

  @Bean
  public Binding cambioCategoriaBinding(Queue cambioCategoriaQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(cambioCategoriaQueue).to(eventosExchange).with(cambioCategoriaRoutingKey);
  }

  @Bean
  public MessageConverter jsonMessageConverter() {
    return new JacksonJsonMessageConverter();
  }
}
