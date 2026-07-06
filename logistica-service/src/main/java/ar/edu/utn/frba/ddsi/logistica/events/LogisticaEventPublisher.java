package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.events.dto.MedioContactoEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LogisticaEventPublisher {
  private final RabbitTemplate rabbitTemplate;
  private final String exchange;
  private final String rutaInicioRoutingKey;
  private final String entregaExitosaDonanteRoutingKey;
  private final String entregaExitosaEntidadBeneficiariaRoutingKey;
  private final String entregaNoSatisfactoriaDonanteRoutingKey;
  private final String entregaNoSatisfactoriaEntidadBeneficiariaRoutingKey;
  private final String entregaNoSatisfactoriaAdminRoutingKey;

  public LogisticaEventPublisher(
    RabbitTemplate rabbitTemplate,
    @Value("${donatrack.events.exchange}") String exchange,
    @Value("${donatrack.events.routing-keys.ruta-inicio}") String rutaInicioRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-exitosa.donante}") String entregaExitosaDonanteRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-exitosa.entidad-beneficiaria}") String entregaExitosaEntidadBeneficiariaRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-no-satisfactoria.donante}") String entregaNoSatisfactoriaDonanteRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-no-satisfactoria.entidad-beneficiaria}") String entregaNoSatisfactoriaEntidadBeneficiariaRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-no-satisfactoria.admin}") String entregaNoSatisfactoriaAdminRoutingKey

    ){
    this.rabbitTemplate = rabbitTemplate;
    this.exchange = exchange;
    this.rutaInicioRoutingKey = rutaInicioRoutingKey;
    this.entregaExitosaDonanteRoutingKey = entregaExitosaDonanteRoutingKey;
    this.entregaExitosaEntidadBeneficiariaRoutingKey = entregaExitosaEntidadBeneficiariaRoutingKey;
    this.entregaNoSatisfactoriaDonanteRoutingKey = entregaNoSatisfactoriaDonanteRoutingKey;
    this.entregaNoSatisfactoriaEntidadBeneficiariaRoutingKey = entregaNoSatisfactoriaEntidadBeneficiariaRoutingKey;
    this.entregaNoSatisfactoriaAdminRoutingKey = entregaNoSatisfactoriaAdminRoutingKey;
  }

  /*
  private MedioContactoEvent toEvent(MedioContacto medio) {
    return new MedioContactoEvent(
      medio.getTipo().name(),
      medio.getValor()
    );
  }
  */
}
