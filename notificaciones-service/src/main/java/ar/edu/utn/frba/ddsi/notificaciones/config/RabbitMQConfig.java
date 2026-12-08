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

  @Value("${donatrack.events.queues.ruta-inicio-donante}")
  private String rutaInicioDonanteQueueName;

  @Value("${donatrack.events.queues.ruta-inicio-entidad-beneficiaria}")
  private String rutaInicioEntidadQueueName;

  @Value("${donatrack.events.queues.entrega-exitosa-donante}")
  private String entregaExitosaDonanteQueueName;

  @Value("${donatrack.events.queues.entrega-exitosa-entidad-beneficiaria}")
  private String entregaExitosaEntidadQueueName;

  @Value("${donatrack.events.queues.entrega-no-satisfactoria-donante}")
  private String entregaNoSatisfactoriaDonanteQueueName;

  @Value("${donatrack.events.queues.entrega-no-satisfactoria-entidad-beneficiaria}")
  private String entregaNoSatisfactoriaEntidadQueueName;

  @Value("${donatrack.events.queues.entrega-no-satisfactoria-admin}")
  private String entregaNoSatisfactoriaAdminQueueName;

  @Value("${donatrack.events.queues.mensaje-bienvenida-donante}")
  private String mensajeBienvenidaDonanteQueueName;

  @Value("${donatrack.events.queues.mensaje-bienvenida-entidad}")
  private String mensajeBienvenidaEntidadQueueName;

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

  @Value("${donatrack.events.routing-keys.ruta-inicio-donante}")
  private String rutaInicioDonanteRoutingKey;

  @Value("${donatrack.events.routing-keys.ruta-inicio-entidad-beneficiaria}")
  private String rutaInicioEntidadRoutingKey;

  @Value("${donatrack.events.routing-keys.entrega-exitosa-donante}")
  private String entregaExitosaDonanteRoutingKey;

  @Value("${donatrack.events.routing-keys.entrega-exitosa-entidad-beneficiaria}")
  private String entregaExitosaEntidadRoutingKey;

  @Value("${donatrack.events.routing-keys.entrega-no-satisfactoria-donante}")
  private String entregaNoSatisfactoriaDonanteRoutingKey;

  @Value("${donatrack.events.routing-keys.entrega-no-satisfactoria-entidad-beneficiaria}")
  private String entregaNoSatisfactoriaEntidadRoutingKey;

  @Value("${donatrack.events.routing-keys.entrega-no-satisfactoria-admin}")
  private String entregaNoSatisfactoriaAdminRoutingKey;

  @Value("${donatrack.events.routing-keys.mensaje-bienvenida-donante}")
  private String mensajeBienvenidaDonanteRoutingKey;

  @Value("${donatrack.events.routing-keys.mensaje-bienvenida-entidad}")
  private String mensajeBienvenidaEntidadRoutingKey;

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
  public Queue rutaInicioDonanteQueue() {
    return QueueBuilder.durable(rutaInicioDonanteQueueName).build();
  }

  @Bean
  public Queue rutaInicioEntidadQueue() {
    return QueueBuilder.durable(rutaInicioEntidadQueueName).build();
  }

  @Bean
  public Queue entregaExitosaDonanteQueue() {
    return QueueBuilder.durable(entregaExitosaDonanteQueueName).build();
  }

  @Bean
  public Queue entregaExitosaEntidadQueue() {
    return QueueBuilder.durable(entregaExitosaEntidadQueueName).build();
  }

  @Bean
  public Queue entregaNoSatisfactoriaDonanteQueue() {
    return QueueBuilder.durable(entregaNoSatisfactoriaDonanteQueueName).build();
  }

  @Bean
  public Queue entregaNoSatisfactoriaEntidadQueue() {
    return QueueBuilder.durable(entregaNoSatisfactoriaEntidadQueueName).build();
  }

  @Bean
  public Queue entregaNoSatisfactoriaAdminQueue() {
    return QueueBuilder.durable(entregaNoSatisfactoriaAdminQueueName).build();
  }

  @Bean
  public Queue mensajeBienvenidaDonanteQueue() {
    return QueueBuilder.durable(mensajeBienvenidaDonanteQueueName).build();
  }

  @Bean
  public Queue mensajeBienvenidaEntidadQueue() {
    return QueueBuilder.durable(mensajeBienvenidaEntidadQueueName).build();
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
  public Binding rutaInicioDonanteBinding(Queue rutaInicioDonanteQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(rutaInicioDonanteQueue).to(eventosExchange).with(rutaInicioDonanteRoutingKey);
  }

  @Bean
  public Binding rutaInicioEntidadBinding(Queue rutaInicioEntidadQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(rutaInicioEntidadQueue).to(eventosExchange).with(rutaInicioEntidadRoutingKey);
  }

  @Bean
  public Binding entregaExitosaDonanteBinding(Queue entregaExitosaDonanteQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(entregaExitosaDonanteQueue).to(eventosExchange).with(entregaExitosaDonanteRoutingKey);
  }

  @Bean
  public Binding entregaExitosaEntidadBinding(Queue entregaExitosaEntidadQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(entregaExitosaEntidadQueue).to(eventosExchange).with(entregaExitosaEntidadRoutingKey);
  }

  @Bean
  public Binding entregaNoSatisfactoriaDonanteBinding(Queue entregaNoSatisfactoriaDonanteQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(entregaNoSatisfactoriaDonanteQueue).to(eventosExchange).with(entregaNoSatisfactoriaDonanteRoutingKey);
  }

  @Bean
  public Binding entregaNoSatisfactoriaEntidadBinding(Queue entregaNoSatisfactoriaEntidadQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(entregaNoSatisfactoriaEntidadQueue).to(eventosExchange).with(entregaNoSatisfactoriaEntidadRoutingKey);
  }

  @Bean
  public Binding entregaNoSatisfactoriaAdminBinding(Queue entregaNoSatisfactoriaAdminQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(entregaNoSatisfactoriaAdminQueue).to(eventosExchange).with(entregaNoSatisfactoriaAdminRoutingKey);
  }

  @Bean
  public Binding mensajeBienvenidaDonanteBinding(Queue mensajeBienvenidaDonanteQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(mensajeBienvenidaDonanteQueue).to(eventosExchange).with(mensajeBienvenidaDonanteRoutingKey);
  }

  @Bean
  public Binding mensajeBienvenidaEntidadBinding(Queue mensajeBienvenidaEntidadQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(mensajeBienvenidaEntidadQueue).to(eventosExchange).with(mensajeBienvenidaEntidadRoutingKey);
  }

  @Bean
  public MessageConverter jsonMessageConverter() {
    return new JacksonJsonMessageConverter();
  }
}
